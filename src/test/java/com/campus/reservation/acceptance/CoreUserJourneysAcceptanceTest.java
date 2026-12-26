package com.campus.reservation.acceptance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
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
 * Acceptance Tests #1 & #2 (RES-20): End-to-end verification of the two primary
 * user journeys specified in docs/SRS.md §6.4 (Detailed Scenarios #1 and #2).
 *
 * <ul>
 *   <li>AT #1: Student room discovery, input validation, valid booking, adjacent slot chaining,
 *       and overlap rejection (UR-01, UR-02, SYS-01..03, SYS-05..07, NFR-04, DEF-01, DEF-02).</li>
 *   <li>AT #2: Administrator reservation filtering, room deactivation preserving existing bookings
 *       (REV-01), inactive-room booking isolation, and reactivation (UR-04, UR-05, SYS-07, SYS-08,
 *       SYS-12, NFR-04, DEF-02).</li>
 * </ul>
 */
@SpringBootTest
class CoreUserJourneysAcceptanceTest {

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
    @DisplayName("AT #1 (Scenario #1): Student browses rooms, validates bounds, books slot, chains adjacent slot, and rejects overlap")
    void acceptanceTest1_studentRoomDiscoveryValidBookingAdjacentSlotAndConflictHandling() throws Exception {
        // Given: Two active study rooms and one inactive maintenance room in the catalog
        Room primaryRoom = roomRepository.save(
                new Room("SR-101", "Library Study Room 101", RoomType.STUDY_ROOM, 6, true)
        );
        roomRepository.save(
                new Room("SR-102", "Library Study Room 102", RoomType.STUDY_ROOM, 4, true)
        );
        roomRepository.save(
                new Room("SR-103", "Maintenance Study Room 103", RoomType.STUDY_ROOM, 8, false)
        );

        // When / Then 1: Student browses full catalog (active + inactive visible) and queries availability (active only)
        mockMvc.perform(get("/api/rooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].code", hasItem("SR-101")))
                .andExpect(jsonPath("$[*].code", hasItem("SR-102")))
                .andExpect(jsonPath("$[*].code", hasItem("SR-103")));

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "10:00")
                        .param("end", "11:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].code", hasItem("SR-101")))
                .andExpect(jsonPath("$[*].code", hasItem("SR-102")))
                .andExpect(jsonPath("$[*].code", not(hasItem("SR-103"))));

        // When / Then 2: Invalid attempts (missing auth, outside hours, <30 min, >64 char userId) are rejected cleanly
        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(primaryRoom.getId(), tomorrow.atTime(10, 0), tomorrow.atTime(11, 0))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("com.campus"))));

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-at1")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(primaryRoom.getId(), tomorrow.atTime(7, 30), tomorrow.atTime(8, 30))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(content().string(not(containsString("java.lang"))));

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-at1")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(primaryRoom.getId(), tomorrow.atTime(10, 0), tomorrow.atTime(10, 20))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(content().string(not(containsString("java.lang"))));

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "s".repeat(65))
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(primaryRoom.getId(), tomorrow.atTime(10, 0), tomorrow.atTime(11, 0))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(content().string(not(containsString("java.lang"))))
                .andExpect(content().string(not(containsString("Exception"))));

        assertThat(reservationRepository.count()).isZero();

        // When / Then 3: Student books SR-101 for 10:00-11:00 -> 201 Created and persisted CONFIRMED
        MvcResult firstBooking = mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-at1")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(primaryRoom.getId(), tomorrow.atTime(10, 0), tomorrow.atTime(11, 0))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.roomId").value(primaryRoom.getId()))
                .andExpect(jsonPath("$.userId").value("student-at1"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andReturn();

        Long firstBookingId = ((Number) JsonPath.read(firstBooking.getResponse().getContentAsString(), "$.id"))
                .longValue();
        Reservation persistedFirst = reservationRepository.findById(firstBookingId).orElseThrow();
        assertThat(persistedFirst.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);

        // When / Then 4: SR-101 disappears from 10:00-11:00 availability while SR-102 stays available
        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "10:00")
                        .param("end", "11:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[*].code", hasItem("SR-102")))
                .andExpect(jsonPath("$[*].code", not(hasItem("SR-101"))));

        // When / Then 5: Adjacent back-to-back slot 11:00-12:00 on SR-101 succeeds (SYS-06)
        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-at2")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(primaryRoom.getId(), tomorrow.atTime(11, 0), tomorrow.atTime(12, 0))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value("student-at2"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        // When / Then 6: Partially overlapping request 10:30-11:30 is rejected with 409 Conflict (sanitized)
        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-at3")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(primaryRoom.getId(), tomorrow.atTime(10, 30), tomorrow.atTime(11, 30))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("com.campus"))));

        assertThat(reservationRepository.findAll()).hasSize(2);
    }

    @Test
    @DisplayName("AT #2 (Scenario #2): Admin filters reservations, deactivates room preserving existing bookings (REV-01), blocks new bookings, and reactivates")
    void acceptanceTest2_adminReservationFilteringRoomDeactivationPreservationAndReactivation() throws Exception {
        // Given: One active study room and one active laboratory with existing confirmed reservations
        Room studyRoom = roomRepository.save(
                new Room("SR-201", "Quiet Study Room 201", RoomType.STUDY_ROOM, 6, true)
        );
        Room labRoom = roomRepository.save(
                new Room("LAB-201", "Systems Lab 201", RoomType.LABORATORY, 16, true)
        );

        MvcResult studentBooking = mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-201")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(studyRoom.getId(), tomorrow.atTime(9, 0), tomorrow.atTime(10, 0))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andReturn();

        Long preservedBookingId = ((Number) JsonPath.read(studentBooking.getResponse().getContentAsString(), "$.id"))
                .longValue();

        // Admin-created lab booking stays CONFIRMED both before and after CR-01
        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(labRoom.getId(), tomorrow.atTime(13, 0), tomorrow.atTime(14, 0))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        // When / Then 1: Non-admin is blocked from admin endpoints (403) and malformed payload is sanitized (DEF-02)
        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "student-201")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(content().string(not(containsString("Exception"))));

        mockMvc.perform(patch("/api/admin/rooms/{id}/status", studyRoom.getId())
                        .header("X-User-Id", "student-201")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": false}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(patch("/api/admin/rooms/{id}/status", studyRoom.getId())
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": \"not-a-boolean\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(content().string(not(containsString("java.lang"))))
                .andExpect(content().string(not(containsString("Jackson"))))
                .andExpect(content().string(not(containsString("com.campus"))));

        // When / Then 2: Admin views all reservations and narrows down using roomId + status + date filters (SYS-08)
        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .param("date", tomorrow.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .param("roomId", studyRoom.getId().toString())
                        .param("status", "CONFIRMED")
                        .param("date", tomorrow.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(preservedBookingId))
                .andExpect(jsonPath("$[0].userId").value("student-201"));

        // When / Then 3: Admin deactivates SR-201 -> excluded from availability, blocks new bookings, preserves existing (REV-01)
        mockMvc.perform(patch("/api/admin/rooms/{id}/status", studyRoom.getId())
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(studyRoom.getId()))
                .andExpect(jsonPath("$.code").value("SR-201"))
                .andExpect(jsonPath("$.active").value(false));

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "14:00")
                        .param("end", "15:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItem("LAB-201")))
                .andExpect(jsonPath("$[*].code", not(hasItem("SR-201"))));

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-202")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(studyRoom.getId(), tomorrow.atTime(14, 0), tomorrow.atTime(15, 0))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(content().string(not(containsString("Exception"))));

        // Preserved booking remains intact for admin review (REV-01)
        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .param("roomId", studyRoom.getId().toString())
                        .param("status", "CONFIRMED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(preservedBookingId));

        assertThat(reservationRepository.findById(preservedBookingId))
                .get()
                .extracting(Reservation::getStatus)
                .isEqualTo(ReservationStatus.CONFIRMED);

        // When / Then 4: Admin reactivates SR-201 -> immediately returns to availability and accepts new booking
        mockMvc.perform(patch("/api/admin/rooms/{id}/status", studyRoom.getId())
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(true));

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "14:00")
                        .param("end", "15:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItem("SR-201")));

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-202")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(studyRoom.getId(), tomorrow.atTime(14, 0), tomorrow.atTime(15, 0))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roomId").value(studyRoom.getId()))
                .andExpect(jsonPath("$.userId").value("student-202"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        assertThat(reservationRepository.findAll()).hasSize(3);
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