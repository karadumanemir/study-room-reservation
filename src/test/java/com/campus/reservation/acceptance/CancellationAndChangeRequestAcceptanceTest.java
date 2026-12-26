package com.campus.reservation.acceptance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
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
import com.campus.reservation.repository.ReservationRepository;
import com.campus.reservation.repository.RoomRepository;
import com.jayway.jsonpath.JsonPath;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * Acceptance Test #3 (RES-30): End-to-end verification of the cancellation, authorization,
 * immediate slot re-booking, and post-MVP change request user journeys specified in
 * docs/SRS.md §6.3, §6.4 (Detailed Scenario #3), and docs/change-log.md.
 *
 * <ul>
 *   <li>AT #3a: Student cancellation protection, owner cancellation, duplicate/terminal state
 *       rejections (REV-03), immediate slot release, re-booking, and preserved audit trail
 *       (UR-03, SYS-09..11, NFR-04, DEF-02).</li>
 *   <li>AT #3b: Post-MVP CR-01 laboratory approval/rejection workflow and CR-02 15-minute
 *       student cancellation cutoff with unconditional ADMIN override (CR-01, CR-02, UR-03,
 *       SYS-09..11, NFR-04, DEF-02).</li>
 * </ul>
 */
@SpringBootTest
class CancellationAndChangeRequestAcceptanceTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private Clock clock;

    private MockMvc mockMvc;
    private LocalDate tomorrow;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        reservationRepository.deleteAll();
        roomRepository.deleteAll();
        tomorrow = LocalDate.now(clock).plusDays(1);
    }

    @AfterEach
    void tearDown() {
        reservationRepository.deleteAll();
        roomRepository.deleteAll();
    }

    @Test
    @DisplayName("AT #3a (Scenario #3): Cancellation enforces auth and state rules, releases slot immediately, allows re-booking, and preserves audit trail")
    void acceptanceTest3a_studentCancellationProtectionSlotReleaseAndAuditTrail() throws Exception {
        // Given: An active study room with one confirmed reservation owned by student-301
        Room studyRoom = roomRepository.save(
                new Room("SR-301", "Collaboration Study Room 301", RoomType.STUDY_ROOM, 6, true)
        );
        LocalDateTime start = tomorrow.atTime(10, 0);
        LocalDateTime end = tomorrow.atTime(11, 0);

        MvcResult created = mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-301")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(studyRoom.getId(), start, end)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andReturn();

        Long firstBookingId = ((Number) JsonPath.read(created.getResponse().getContentAsString(), "$.id"))
                .longValue();

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "10:00")
                        .param("end", "11:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", not(hasItem("SR-301"))));

        // When / Then 1: Missing headers, unrecognized role, non-owner student, and unknown ID are rejected cleanly
        MvcResult missingAuth = mockMvc.perform(delete("/api/reservations/{id}", firstBookingId))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andReturn();
        assertSanitizedError(missingAuth.getResponse().getContentAsString());

        MvcResult invalidRole = mockMvc.perform(delete("/api/reservations/{id}", firstBookingId)
                        .header("X-User-Id", "student-301")
                        .header("X-User-Role", "GUEST"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andReturn();
        assertSanitizedError(invalidRole.getResponse().getContentAsString());

        MvcResult nonOwner = mockMvc.perform(delete("/api/reservations/{id}", firstBookingId)
                        .header("X-User-Id", "student-302")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andReturn();
        assertSanitizedError(nonOwner.getResponse().getContentAsString());

        assertThat(reservationRepository.findById(firstBookingId))
                .get()
                .extracting(Reservation::getStatus)
                .isEqualTo(ReservationStatus.CONFIRMED);

        MvcResult notFound = mockMvc.perform(delete("/api/reservations/{id}", 999999L)
                        .header("X-User-Id", "student-301")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andReturn();
        assertSanitizedError(notFound.getResponse().getContentAsString());

        // When / Then 2: Owner cancels active booking -> 200 OK with soft-cancel status CANCELLED
        mockMvc.perform(delete("/api/reservations/{id}", firstBookingId)
                        .header("X-User-Id", "student-301")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(firstBookingId))
                .andExpect(jsonPath("$.roomId").value(studyRoom.getId()))
                .andExpect(jsonPath("$.userId").value("student-301"))
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty());

        // When / Then 3: Repeated cancellation returns 409 (REV-03), while non-owner still gets 403 first (Rule 4)
        MvcResult ownerRepeat = mockMvc.perform(delete("/api/reservations/{id}", firstBookingId)
                        .header("X-User-Id", "student-301")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andReturn();
        assertSanitizedError(ownerRepeat.getResponse().getContentAsString());

        MvcResult adminRepeat = mockMvc.perform(delete("/api/reservations/{id}", firstBookingId)
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andReturn();
        assertSanitizedError(adminRepeat.getResponse().getContentAsString());

        MvcResult nonOwnerOnCancelled = mockMvc.perform(delete("/api/reservations/{id}", firstBookingId)
                        .header("X-User-Id", "student-302")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andReturn();
        assertSanitizedError(nonOwnerOnCancelled.getResponse().getContentAsString());

        // When / Then 4: Slot immediately returns to availability and another student re-books it
        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "10:00")
                        .param("end", "11:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItem("SR-301")));

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-302")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(studyRoom.getId(), start, end)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value("student-302"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        // Admin audit view preserves the CANCELLED row alongside the new CONFIRMED booking
        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .param("roomId", studyRoom.getId().toString())
                        .param("status", "CANCELLED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(firstBookingId))
                .andExpect(jsonPath("$[0].status").value("CANCELLED"));

        assertThat(reservationRepository.findAll()).hasSize(2);
    }

    @Test
    @DisplayName("AT #3b (CR-01 & CR-02): Student lab booking follows approval/rejection workflow and 15-min cutoff yields to admin override")
    void acceptanceTest3b_cr01LabApprovalRejectionAndCr02CutoffWithAdminOverride() throws Exception {
        // Given: One active laboratory and one active study room
        Room labRoom = roomRepository.save(
                new Room("LAB-301", "Embedded Systems Lab 301", RoomType.LABORATORY, 20, true)
        );
        Room studyRoom = roomRepository.save(
                new Room("SR-302", "Reading Study Room 302", RoomType.STUDY_ROOM, 4, true)
        );

        // Part A (CR-01): Student lab request starts PENDING_APPROVAL, blocks slot, rejects cleanly, then second request is approved
        LocalDateTime labStart = tomorrow.atTime(14, 0);
        LocalDateTime labEnd = tomorrow.atTime(15, 0);

        MvcResult firstLabRequest = mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-301")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(labRoom.getId(), labStart, labEnd)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING_APPROVAL"))
                .andReturn();

        Long firstPendingId = ((Number) JsonPath.read(firstLabRequest.getResponse().getContentAsString(), "$.id"))
                .longValue();

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "14:00")
                        .param("end", "15:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", not(hasItem("LAB-301"))));

        MvcResult competingLabBooking = mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-302")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(labRoom.getId(), labStart, labEnd)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andReturn();
        assertSanitizedError(competingLabBooking.getResponse().getContentAsString());

        MvcResult unauthorizedApprove = mockMvc.perform(
                        patch("/api/admin/reservations/{id}/approve", firstPendingId)
                                .header("X-User-Id", "student-301")
                                .header("X-User-Role", "STUDENT"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andReturn();
        assertSanitizedError(unauthorizedApprove.getResponse().getContentAsString());

        assertThat(reservationRepository.findById(firstPendingId))
                .get()
                .extracting(Reservation::getStatus)
                .isEqualTo(ReservationStatus.PENDING_APPROVAL);

        mockMvc.perform(patch("/api/admin/reservations/{id}/reject", firstPendingId)
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(firstPendingId))
                .andExpect(jsonPath("$.status").value("REJECTED"));

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "14:00")
                        .param("end", "15:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItem("LAB-301")));

        MvcResult cancelRejected = mockMvc.perform(delete("/api/reservations/{id}", firstPendingId)
                        .header("X-User-Id", "student-301")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andReturn();
        assertSanitizedError(cancelRejected.getResponse().getContentAsString());

        MvcResult secondLabRequest = mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-302")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(labRoom.getId(), labStart, labEnd)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING_APPROVAL"))
                .andReturn();

        Long secondPendingId = ((Number) JsonPath.read(secondLabRequest.getResponse().getContentAsString(), "$.id"))
                .longValue();

        mockMvc.perform(patch("/api/admin/reservations/{id}/approve", secondPendingId)
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(secondPendingId))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .param("roomId", labRoom.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].status", containsInAnyOrder("REJECTED", "CONFIRMED")));

        // Part B (CR-02): Persist near-start booking directly relative to Clock for 24/7 determinism
        LocalDateTime nearStart = LocalDateTime.now(clock).plusMinutes(10);
        Reservation nearStartReservation = reservationRepository.save(new Reservation(
                studyRoom.getId(),
                "student-303",
                nearStart,
                nearStart.plusHours(1),
                ReservationStatus.CONFIRMED
        ));
        Long nearStartId = nearStartReservation.getId();

        MvcResult cutoffBlocked = mockMvc.perform(delete("/api/reservations/{id}", nearStartId)
                        .header("X-User-Id", "student-303")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andReturn();
        assertSanitizedError(cutoffBlocked.getResponse().getContentAsString());

        assertThat(reservationRepository.findById(nearStartId))
                .get()
                .extracting(Reservation::getStatus)
                .isEqualTo(ReservationStatus.CONFIRMED);

        MvcResult nonOwnerInsideCutoff = mockMvc.perform(delete("/api/reservations/{id}", nearStartId)
                        .header("X-User-Id", "student-304")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andReturn();
        assertSanitizedError(nonOwnerInsideCutoff.getResponse().getContentAsString());

        mockMvc.perform(delete("/api/reservations/{id}", nearStartId)
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(nearStartId))
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        assertThat(reservationRepository.findById(nearStartId))
                .get()
                .extracting(Reservation::getStatus)
                .isEqualTo(ReservationStatus.CANCELLED);
    }

    private void assertSanitizedError(String body) {
        assertThat(body).isNotBlank();
        assertThat(body).doesNotContain("java.lang", "Exception", "com.campus", "Jackson");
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
