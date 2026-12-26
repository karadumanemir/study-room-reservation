package com.campus.reservation.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.campus.reservation.domain.Reservation;
import com.campus.reservation.domain.ReservationStatus;
import com.campus.reservation.domain.Room;
import com.campus.reservation.domain.RoomType;
import com.campus.reservation.exception.ConflictException;
import com.campus.reservation.repository.ReservationRepository;
import com.campus.reservation.repository.RoomRepository;
import com.campus.reservation.service.ReservationCancellationService;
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
 * Integration Test #3 (RES-19): End-to-end verification of reservation cancellation,
 * owner/admin authorization, invalid-state precedence, immediate slot release,
 * re-booking, and administrative audit/deactivation workflows
 * (UR-03, SYS-05..SYS-12, FBS-02, REV-01, REV-03, OQ-05, NFR-04).
 */
@SpringBootTest
class ReservationCancellationEndToEndIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private ReservationCancellationService cancellationService;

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
        studyRoom = roomRepository.save(new Room("SR-301", "Study Room 301", RoomType.STUDY_ROOM, 6, true));
        labRoom = roomRepository.save(new Room("LAB-301", "Systems Lab 301", RoomType.LABORATORY, 20, true));
    }

    @AfterEach
    void tearDown() {
        reservationRepository.deleteAll();
        roomRepository.deleteAll();
    }

    @Test
    void shouldCompleteFullOwnerCancellationSlotReleaseRebookingAndAdminAuditJourney() throws Exception {
        LocalDateTime start = tomorrow.atTime(10, 0);
        LocalDateTime end = tomorrow.atTime(11, 0);

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "10:00")
                        .param("end", "11:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItem("SR-301")));

        Long firstBookingId = createBooking(studyRoom.getId(), start, end, "student-01", "STUDENT");

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "10:00")
                        .param("end", "11:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", not(hasItem("SR-301"))));

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-02")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(studyRoom.getId(), start, end)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        mockMvc.perform(delete("/api/reservations/{id}", firstBookingId)
                        .header("X-User-Id", "student-01")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(firstBookingId))
                .andExpect(jsonPath("$.roomId").value(studyRoom.getId()))
                .andExpect(jsonPath("$.userId").value("student-01"))
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty());

        // Re-cancelling an already CANCELLED reservation must return 409 Conflict (REV-03 / SYS-10).
        mockMvc.perform(delete("/api/reservations/{id}", firstBookingId)
                        .header("X-User-Id", "student-01")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("at com.campus"))));

        // Cancelled slot must immediately reappear in availability queries (SYS-11).
        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "10:00")
                        .param("end", "11:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItem("SR-301")));

        Long rebookedId = createBooking(studyRoom.getId(), start, end, "student-02", "STUDENT");
        assertThat(rebookedId).isNotEqualTo(firstBookingId);

        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .param("roomId", studyRoom.getId().toString())
                        .param("date", tomorrow.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].userId", hasItem("student-01")))
                .andExpect(jsonPath("$[*].userId", hasItem("student-02")))
                .andExpect(jsonPath("$[*].status", hasItem("CANCELLED")))
                .andExpect(jsonPath("$[*].status", hasItem("CONFIRMED")));

        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .param("roomId", studyRoom.getId().toString())
                        .param("status", "CANCELLED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(firstBookingId))
                .andExpect(jsonPath("$[0].userId").value("student-01"))
                .andExpect(jsonPath("$[0].status").value("CANCELLED"));
    }

    @Test
    void shouldAllowAdminOverrideCancellationReleaseSlotAndRejectReCancellation() throws Exception {
        LocalDateTime start = tomorrow.atTime(14, 0);
        LocalDateTime end = tomorrow.atTime(15, 0);

        Long bookingId = createBooking(labRoom.getId(), start, end, "student-01", "STUDENT", "PENDING_APPROVAL");

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "14:00")
                        .param("end", "15:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", not(hasItem("LAB-301"))));

        mockMvc.perform(delete("/api/reservations/{id}", bookingId)
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bookingId))
                .andExpect(jsonPath("$.roomId").value(labRoom.getId()))
                .andExpect(jsonPath("$.userId").value("student-01"))
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        mockMvc.perform(delete("/api/reservations/{id}", bookingId)
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "14:00")
                        .param("end", "15:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItem("LAB-301")));

        Long newBookingId = createBooking(labRoom.getId(), start, end, "student-03", "STUDENT", "PENDING_APPROVAL");
        assertThat(newBookingId).isNotEqualTo(bookingId);

        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .param("roomId", labRoom.getId().toString())
                        .param("status", "CANCELLED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(bookingId))
                .andExpect(jsonPath("$[0].userId").value("student-01"));
    }

    @Test
    void shouldBlockUnauthorizedStudentMissingHeadersAndInvalidRoleAcrossEndpointsWithoutMutation() throws Exception {
        LocalDateTime start = tomorrow.atTime(11, 0);
        LocalDateTime end = tomorrow.atTime(12, 0);
        Long bookingId = createBooking(studyRoom.getId(), start, end, "student-01", "STUDENT");
        String expectedPath = "/api/reservations/" + bookingId;

        mockMvc.perform(delete("/api/reservations/{id}", bookingId)
                        .header("X-User-Id", "student-02")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path").value(expectedPath))
                .andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("at com.campus"))));

        // Missing both headers
        mockMvc.perform(delete("/api/reservations/{id}", bookingId))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("at com.campus"))));

        // Missing X-User-Role
        mockMvc.perform(delete("/api/reservations/{id}", bookingId)
                        .header("X-User-Id", "student-01"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("at com.campus"))));

        // Blank X-User-Id
        mockMvc.perform(delete("/api/reservations/{id}", bookingId)
                        .header("X-User-Id", "   ")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("at com.campus"))));

        // Blank X-User-Role
        mockMvc.perform(delete("/api/reservations/{id}", bookingId)
                        .header("X-User-Id", "student-01")
                        .header("X-User-Role", " "))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("at com.campus"))));

        // Unrecognized X-User-Role returns 400 Bad Request without stack trace leakage (OQ-05)
        mockMvc.perform(delete("/api/reservations/{id}", bookingId)
                        .header("X-User-Id", "student-01")
                        .header("X-User-Role", "GUEST"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("at com.campus"))));

        // Confirm zero database mutation and slot remains blocked.
        assertThat(reservationRepository.findById(bookingId))
                .get()
                .extracting(Reservation::getStatus)
                .isEqualTo(ReservationStatus.CONFIRMED);

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "11:00")
                        .param("end", "12:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", not(hasItem("SR-301"))));

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-02")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(studyRoom.getId(), start, end)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        // After owner cancels, authorization check must still precede state check (SYS-10 AC #4).
        mockMvc.perform(delete("/api/reservations/{id}", bookingId)
                        .header("X-User-Id", "student-01")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        mockMvc.perform(delete("/api/reservations/{id}", bookingId)
                        .header("X-User-Id", "student-02")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void shouldEnforceNotFoundAndCompletedStateTransitionPrecedence() throws Exception {
        mockMvc.perform(delete("/api/reservations/{id}", 999999L)
                        .header("X-User-Id", "student-01")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/api/reservations/999999"))
                .andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("at com.campus"))));

        mockMvc.perform(delete("/api/reservations/{id}", 999999L)
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("at com.campus"))));

        // Unauthenticated caller must receive 403 before existence lookup.
        mockMvc.perform(delete("/api/reservations/{id}", 999999L))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        Reservation completed = reservationRepository.save(new Reservation(
                studyRoom.getId(),
                "student-01",
                tomorrow.atTime(12, 0),
                tomorrow.atTime(13, 0),
                ReservationStatus.COMPLETED
        ));

        mockMvc.perform(delete("/api/reservations/{id}", completed.getId())
                        .header("X-User-Id", "student-01")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        mockMvc.perform(delete("/api/reservations/{id}", completed.getId())
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        mockMvc.perform(delete("/api/reservations/{id}", completed.getId())
                        .header("X-User-Id", "student-02")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        assertThat(reservationRepository.findById(completed.getId()))
                .get()
                .extracting(Reservation::getStatus)
                .isEqualTo(ReservationStatus.COMPLETED);
    }

    @Test
    void shouldAllowAdminToSelectivelyCancelPreservedBookingOnDeactivatedRoomWithoutExposingSlot()
            throws Exception {
        LocalDateTime start = tomorrow.atTime(15, 0);
        LocalDateTime end = tomorrow.atTime(16, 0);

        Long bookingId = createBooking(labRoom.getId(), start, end, "student-01", "STUDENT", "PENDING_APPROVAL");

        mockMvc.perform(patch("/api/admin/rooms/{id}/status", labRoom.getId())
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        // Existing PENDING_APPROVAL lab reservation must be preserved for admin review (REV-01, CR-01).
        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .param("roomId", labRoom.getId().toString())
                        .param("status", "PENDING_APPROVAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(bookingId))
                .andExpect(jsonPath("$[0].status").value("PENDING_APPROVAL"));

        mockMvc.perform(delete("/api/reservations/{id}", bookingId)
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bookingId))
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        // Deactivated room must remain hidden and unbookable even after its reservation is cancelled (SYS-07).
        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "15:00")
                        .param("end", "16:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", not(hasItem("LAB-301"))));

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-02")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(labRoom.getId(), start, end)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        mockMvc.perform(patch("/api/admin/rooms/{id}/status", labRoom.getId())
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(true));

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "15:00")
                        .param("end", "16:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItem("LAB-301")));

        createBooking(labRoom.getId(), start, end, "student-02", "STUDENT", "PENDING_APPROVAL");
    }

    @Test
    void shouldSerializeConcurrentCancellationRequestsWithSingleSuccessAndSingleConflict() throws Exception {
        final int concurrentRounds = 15;
        LocalDateTime start = tomorrow.atTime(16, 0);
        LocalDateTime end = tomorrow.atTime(17, 0);

        for (int round = 1; round <= concurrentRounds; round++) {
            Reservation booking = reservationRepository.save(new Reservation(
                    studyRoom.getId(),
                    "student-01",
                    start,
                    end,
                    ReservationStatus.CONFIRMED
            ));
            Long bookingId = booking.getId();

            ExecutorService executor = Executors.newFixedThreadPool(2);
            CountDownLatch readyLatch = new CountDownLatch(2);
            CountDownLatch startLatch = new CountDownLatch(1);
            AtomicInteger successCount = new AtomicInteger(0);
            AtomicInteger conflictCount = new AtomicInteger(0);
            List<Throwable> unexpectedErrors = new CopyOnWriteArrayList<>();

            try {
                Runnable ownerCancel = () -> executeCancel(
                        bookingId, "student-01", "STUDENT",
                        readyLatch, startLatch, successCount, conflictCount, unexpectedErrors
                );
                Runnable adminCancel = () -> executeCancel(
                        bookingId, "admin-01", "ADMIN",
                        readyLatch, startLatch, successCount, conflictCount, unexpectedErrors
                );

                Future<?> f1 = executor.submit(ownerCancel);
                Future<?> f2 = executor.submit(adminCancel);

                assertThat(readyLatch.await(5, TimeUnit.SECONDS)).isTrue();
                startLatch.countDown();

                f1.get(10, TimeUnit.SECONDS);
                f2.get(10, TimeUnit.SECONDS);
            } finally {
                executor.shutdownNow();
                executor.awaitTermination(5, TimeUnit.SECONDS);
            }

            assertThat(unexpectedErrors)
                    .as("Round %d unexpected errors", round)
                    .isEmpty();
            assertThat(successCount.get())
                    .as("Round %d: expected exactly 1 successful cancellation", round)
                    .isEqualTo(1);
            assertThat(conflictCount.get())
                    .as("Round %d: expected exactly 1 ConflictException", round)
                    .isEqualTo(1);
            assertThat(reservationRepository.findById(bookingId))
                    .get()
                    .extracting(Reservation::getStatus)
                    .isEqualTo(ReservationStatus.CANCELLED);
        }

        // After concurrent cancellations, slot must be available and all audit rows retained.
        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "16:00")
                        .param("end", "17:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItem("SR-301")));

        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .param("roomId", studyRoom.getId().toString())
                        .param("status", "CANCELLED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(concurrentRounds)));
    }

    private void executeCancel(
            Long bookingId,
            String userId,
            String userRole,
            CountDownLatch readyLatch,
            CountDownLatch startLatch,
            AtomicInteger successCount,
            AtomicInteger conflictCount,
            List<Throwable> unexpectedErrors
    ) {
        readyLatch.countDown();
        try {
            startLatch.await(5, TimeUnit.SECONDS);
            cancellationService.cancelReservation(bookingId, userId, userRole);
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
            String userRole
    ) throws Exception {
        return createBooking(roomId, startTime, endTime, userId, userRole, "CONFIRMED");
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
