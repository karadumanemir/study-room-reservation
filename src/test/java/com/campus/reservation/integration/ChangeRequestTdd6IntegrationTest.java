package com.campus.reservation.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.campus.reservation.domain.Reservation;
import com.campus.reservation.domain.ReservationStatus;
import com.campus.reservation.domain.Room;
import com.campus.reservation.domain.RoomType;
import com.campus.reservation.exception.ConflictException;
import com.campus.reservation.repository.ReservationRepository;
import com.campus.reservation.repository.RoomRepository;
import com.campus.reservation.service.AdminService;
import com.jayway.jsonpath.JsonPath;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * TDD-6 (RES-14): End-to-end verification of approved post-MVP change requests:
 * CR-01 (LABORATORY approval workflow: PENDING_APPROVAL, ADMIN approve/reject, REJECTED)
 * and CR-02 (15-minute student cancellation cutoff with unconditional ADMIN override).
 */
@SpringBootTest
class ChangeRequestTdd6IntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private AdminService adminService;

    @Autowired
    private Clock clock;

    private MockMvc mockMvc;
    private LocalDate tomorrow;
    private Room studyRoom;
    private Room labRoom;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        reservationRepository.deleteAll();
        roomRepository.deleteAll();

        tomorrow = LocalDate.now(clock).plusDays(1);
        studyRoom = roomRepository.save(new Room("SR-601", "Study Room 601", RoomType.STUDY_ROOM, 6, true));
        labRoom = roomRepository.save(new Room("LAB-601", "Robotics Lab 601", RoomType.LABORATORY, 20, true));
    }

    @AfterEach
    void tearDown() {
        reservationRepository.deleteAll();
        roomRepository.deleteAll();
    }

    @Test
    void cr01StudentLaboratoryBookingStartsPendingApprovalAndBlocksOverlapUntilRejected() throws Exception {
        LocalDateTime start = tomorrow.atTime(10, 0);
        LocalDateTime end = tomorrow.atTime(11, 0);

        Long pendingId = createBooking(labRoom.getId(), start, end, "student-01", "STUDENT", "PENDING_APPROVAL");

        // Pending laboratory reservation must hold the slot against availability and overlaps.
        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "10:00")
                        .param("end", "11:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", not(hasItem("LAB-601"))));

        MvcResult overlapResult = mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-02")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(labRoom.getId(), start, end)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andReturn();
        assertSanitizedError(overlapResult.getResponse().getContentAsString());

        mockMvc.perform(patch("/api/admin/reservations/{id}/reject", pendingId)
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(pendingId))
                .andExpect(jsonPath("$.status").value("REJECTED"));

        // Rejecting must immediately release the slot while preserving the REJECTED audit row.
        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "10:00")
                        .param("end", "11:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItem("LAB-601")));

        Long secondPendingId = createBooking(labRoom.getId(), start, end, "student-02", "STUDENT", "PENDING_APPROVAL");
        assertThat(secondPendingId).isNotEqualTo(pendingId);

        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .param("roomId", labRoom.getId().toString())
                        .param("status", "REJECTED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(pendingId))
                .andExpect(jsonPath("$[0].status").value("REJECTED"));
    }

    @Test
    void cr01AdminApprovesPendingLaboratoryReservationAndAdminDirectBookingIsConfirmed() throws Exception {
        Long pendingId = createBooking(
                labRoom.getId(), tomorrow.atTime(11, 0), tomorrow.atTime(12, 0),
                "student-01", "STUDENT", "PENDING_APPROVAL"
        );

        mockMvc.perform(patch("/api/admin/reservations/{id}/approve", pendingId)
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(pendingId))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        // Re-approving or rejecting an already CONFIRMED reservation must fail with sanitized 409.
        MvcResult reApprove = mockMvc.perform(patch("/api/admin/reservations/{id}/approve", pendingId)
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andReturn();
        assertSanitizedError(reApprove.getResponse().getContentAsString());

        MvcResult rejectConfirmed = mockMvc.perform(patch("/api/admin/reservations/{id}/reject", pendingId)
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andReturn();
        assertSanitizedError(rejectConfirmed.getResponse().getContentAsString());

        // ADMIN booking a laboratory directly and STUDENT booking a study room both stay CONFIRMED.
        createBooking(
                labRoom.getId(), tomorrow.atTime(12, 0), tomorrow.atTime(13, 0),
                "admin-01", "ADMIN", "CONFIRMED"
        );
        createBooking(
                studyRoom.getId(), tomorrow.atTime(11, 0), tomorrow.atTime(12, 0),
                "student-01", "STUDENT", "CONFIRMED"
        );
    }

    @Test
    void cr01ApproveAndRejectEnforceAdminAuthorizationNotFoundAndNonPendingConflicts() throws Exception {
        Reservation pending = reservationRepository.save(new Reservation(
                labRoom.getId(), "student-01",
                tomorrow.atTime(13, 0), tomorrow.atTime(14, 0),
                ReservationStatus.PENDING_APPROVAL
        ));

        for (String action : List.of("approve", "reject")) {
            MvcResult studentAttempt = mockMvc.perform(
                            patch("/api/admin/reservations/{id}/" + action, pending.getId())
                                    .header("X-User-Id", "student-01")
                                    .header("X-User-Role", "STUDENT"))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.status").value(403))
                    .andReturn();
            assertSanitizedError(studentAttempt.getResponse().getContentAsString());

            MvcResult missingHeaders = mockMvc.perform(
                            patch("/api/admin/reservations/{id}/" + action, pending.getId()))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.status").value(403))
                    .andReturn();
            assertSanitizedError(missingHeaders.getResponse().getContentAsString());

            MvcResult blankRole = mockMvc.perform(
                            patch("/api/admin/reservations/{id}/" + action, pending.getId())
                                    .header("X-User-Id", "admin-01")
                                    .header("X-User-Role", "  "))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.status").value(403))
                    .andReturn();
            assertSanitizedError(blankRole.getResponse().getContentAsString());

            MvcResult invalidRole = mockMvc.perform(
                            patch("/api/admin/reservations/{id}/" + action, pending.getId())
                                    .header("X-User-Id", "admin-01")
                                    .header("X-User-Role", "GUEST"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andReturn();
            assertSanitizedError(invalidRole.getResponse().getContentAsString());

            mockMvc.perform(patch("/api/admin/reservations/{id}/" + action, 999999L)
                            .header("X-User-Id", "admin-01")
                            .header("X-User-Role", "ADMIN"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404));
        }

        // Verify zero unauthorized mutations on the pending booking.
        assertThat(reservationRepository.findById(pending.getId()))
                .get()
                .extracting(Reservation::getStatus)
                .isEqualTo(ReservationStatus.PENDING_APPROVAL);

        for (ReservationStatus nonPending : List.of(
                ReservationStatus.CANCELLED,
                ReservationStatus.COMPLETED,
                ReservationStatus.REJECTED)) {
            Reservation row = reservationRepository.save(new Reservation(
                    labRoom.getId(), "student-01",
                    tomorrow.atTime(15, 0), tomorrow.atTime(16, 0),
                    nonPending
            ));

            mockMvc.perform(patch("/api/admin/reservations/{id}/approve", row.getId())
                            .header("X-User-Id", "admin-01")
                            .header("X-User-Role", "ADMIN"))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.status").value(409));

            mockMvc.perform(patch("/api/admin/reservations/{id}/reject", row.getId())
                            .header("X-User-Id", "admin-01")
                            .header("X-User-Role", "ADMIN"))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.status").value(409));
        }
    }

    @Test
    void cr01ConcurrentApproveAndRejectSerializeViaPessimisticLock() throws Exception {
        final int rounds = 10;
        for (int round = 1; round <= rounds; round++) {
            Reservation pending = reservationRepository.save(new Reservation(
                    labRoom.getId(), "student-01",
                    tomorrow.atTime(16, 0), tomorrow.atTime(17, 0),
                    ReservationStatus.PENDING_APPROVAL
            ));
            Long bookingId = pending.getId();

            ExecutorService executor = Executors.newFixedThreadPool(2);
            CountDownLatch readyLatch = new CountDownLatch(2);
            CountDownLatch startLatch = new CountDownLatch(1);
            AtomicInteger successCount = new AtomicInteger(0);
            AtomicInteger conflictCount = new AtomicInteger(0);
            List<Throwable> unexpectedErrors = new CopyOnWriteArrayList<>();

            try {
                Future<?> approveTask = executor.submit(() -> executeAdminDecision(
                        () -> adminService.approveReservation(bookingId, "admin-01", "ADMIN"),
                        readyLatch, startLatch, successCount, conflictCount, unexpectedErrors
                ));
                Future<?> rejectTask = executor.submit(() -> executeAdminDecision(
                        () -> adminService.rejectReservation(bookingId, "admin-02", "ADMIN"),
                        readyLatch, startLatch, successCount, conflictCount, unexpectedErrors
                ));

                assertThat(readyLatch.await(5, TimeUnit.SECONDS)).isTrue();
                startLatch.countDown();

                approveTask.get(10, TimeUnit.SECONDS);
                rejectTask.get(10, TimeUnit.SECONDS);
            } finally {
                executor.shutdownNow();
                executor.awaitTermination(5, TimeUnit.SECONDS);
            }

            assertThat(unexpectedErrors).as("Round %d unexpected errors", round).isEmpty();
            assertThat(successCount.get()).as("Round %d successes", round).isEqualTo(1);
            assertThat(conflictCount.get()).as("Round %d conflicts", round).isEqualTo(1);
            assertThat(reservationRepository.findById(bookingId).orElseThrow().getStatus())
                    .isIn(ReservationStatus.CONFIRMED, ReservationStatus.REJECTED);
        }
    }

    @Test
    void cr02StudentCancellationEnforces15MinuteCutoffWhileAdminRetainsOverride() throws Exception {
        // Owner cancelling a PENDING_APPROVAL laboratory booking well ahead of cutoff succeeds (CR-01 + CR-02).
        Long pendingId = createBooking(
                labRoom.getId(), tomorrow.atTime(10, 0), tomorrow.atTime(11, 0),
                "student-01", "STUDENT", "PENDING_APPROVAL"
        );
        mockMvc.perform(delete("/api/reservations/{id}", pendingId)
                        .header("X-User-Id", "student-01")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        // Persist directly relative to injected Clock so this cutoff test is deterministic 24/7.
        LocalDateTime now = LocalDateTime.now(clock);
        Reservation nearStart = reservationRepository.save(new Reservation(
                studyRoom.getId(), "student-01",
                now.plusMinutes(10), now.plusMinutes(70),
                ReservationStatus.CONFIRMED
        ));
        Long nearId = nearStart.getId();

        MvcResult studentBlocked = mockMvc.perform(delete("/api/reservations/{id}", nearId)
                        .header("X-User-Id", "student-01")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andReturn();
        assertSanitizedError(studentBlocked.getResponse().getContentAsString());

        assertThat(reservationRepository.findById(nearId))
                .get()
                .extracting(Reservation::getStatus)
                .isEqualTo(ReservationStatus.CONFIRMED);

        // Authorization check must still precede cutoff check for non-owner students.
        mockMvc.perform(delete("/api/reservations/{id}", nearId)
                        .header("X-User-Id", "student-02")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        // ADMIN retains unconditional override authority inside the 15-minute window.
        mockMvc.perform(delete("/api/reservations/{id}", nearId)
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(nearId))
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    private void executeAdminDecision(
            Runnable decision,
            CountDownLatch readyLatch,
            CountDownLatch startLatch,
            AtomicInteger successCount,
            AtomicInteger conflictCount,
            List<Throwable> unexpectedErrors
    ) {
        readyLatch.countDown();
        try {
            startLatch.await(5, TimeUnit.SECONDS);
            decision.run();
            successCount.incrementAndGet();
        } catch (ConflictException ex) {
            conflictCount.incrementAndGet();
        } catch (Throwable ex) {
            unexpectedErrors.add(ex);
        }
    }

    private Long createBooking(
            Long roomId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String userId,
            String userRole,
            String expectedStatus
    ) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", userId)
                        .header("X-User-Role", userRole)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(roomId, startTime, endTime)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.status").value(expectedStatus))
                .andReturn();

        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private void assertSanitizedError(String body) {
        assertThat(body).isNotBlank();
        assertThat(body).doesNotContain("java.lang", "Exception", "com.campus");
    }

    private String bookingJson(Long roomId, LocalDateTime startTime, LocalDateTime endTime) {
        return """
                {
                  "roomId": %d,
                  "startTime": "%s",
                  "endTime": "%s"
                }
                """.formatted(roomId, startTime, endTime);
    }
}
