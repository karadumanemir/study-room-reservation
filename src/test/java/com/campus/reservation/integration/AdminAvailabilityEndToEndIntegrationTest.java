package com.campus.reservation.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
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
import com.campus.reservation.repository.ReservationRepository;
import com.campus.reservation.repository.RoomRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * Integration Test #2 (RES-18): End-to-end verification across room availability,
 * reservation creation, administrator filtering/cancellation, room activation toggles,
 * and sanitized error responses (SYS-05, SYS-06, SYS-07, SYS-08, SYS-12, NFR-04).
 */
@SpringBootTest
class AdminAvailabilityEndToEndIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    private MockMvc mockMvc;
    private LocalDate tomorrow;
    private Room studyRoom;
    private Room activeLab;
    private Room inactiveLab;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        reservationRepository.deleteAll();
        roomRepository.deleteAll();

        tomorrow = LocalDate.now().plusDays(1);
        studyRoom = roomRepository.save(new Room("SR-101", "Study Room 101", RoomType.STUDY_ROOM, 6, true));
        activeLab = roomRepository.save(new Room("LAB-201", "AI Lab", RoomType.LABORATORY, 20, true));
        inactiveLab = roomRepository.save(new Room("LAB-202", "Maintenance Lab", RoomType.LABORATORY, 16, false));
    }

    @AfterEach
    void tearDown() {
        reservationRepository.deleteAll();
        roomRepository.deleteAll();
    }

    @Test
    void studentBookingUpdatesAvailabilityAndAppearsInAdminFilters() throws Exception {
        mockMvc.perform(get("/api/rooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].code", contains("LAB-201", "LAB-202", "SR-101")));

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "10:00")
                        .param("end", "11:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", contains("LAB-201", "SR-101")));

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-201")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(studyRoom.getId(), tomorrow.atTime(10, 0), tomorrow.atTime(11, 0))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roomId").value(studyRoom.getId()))
                .andExpect(jsonPath("$.userId").value("student-201"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        // Occupied slot excludes SR-101; adjacent slot (11:00-12:00) keeps SR-101 available.
        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "10:00")
                        .param("end", "11:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", contains("LAB-201")));

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "11:00")
                        .param("end", "12:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", contains("LAB-201", "SR-101")));

        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .param("roomId", studyRoom.getId().toString())
                        .param("status", "CONFIRMED")
                        .param("date", tomorrow.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].userId").value("student-201"))
                .andExpect(jsonPath("$[0].status").value("CONFIRMED"));
    }

    @Test
    void adminRoomDeactivationBlocksNewBookingsPreservesExistingAndReactivationRestoresFlow() throws Exception {
        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-301")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(activeLab.getId(), tomorrow.atTime(14, 0), tomorrow.atTime(15, 0))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING_APPROVAL"));

        mockMvc.perform(patch("/api/admin/rooms/{id}/status", activeLab.getId())
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(activeLab.getId()))
                .andExpect(jsonPath("$.active").value(false));

        // Deactivated room is excluded from availability and rejects new bookings with 409.
        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "16:00")
                        .param("end", "17:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", contains("SR-101")));

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-302")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(activeLab.getId(), tomorrow.atTime(16, 0), tomorrow.atTime(17, 0))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        // Existing pending laboratory reservation remains preserved per REV-01 and CR-01.
        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .param("roomId", activeLab.getId().toString())
                        .param("status", "PENDING_APPROVAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].userId").value("student-301"));

        // Reactivating the room restores availability and allows booking the 16:00-17:00 slot.
        mockMvc.perform(patch("/api/admin/rooms/{id}/status", activeLab.getId())
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(true));

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "16:00")
                        .param("end", "17:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", contains("LAB-201", "SR-101")));

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-302")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(activeLab.getId(), tomorrow.atTime(16, 0), tomorrow.atTime(17, 0))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING_APPROVAL"));
    }

    @Test
    void adminCancelsStudentBookingReleasingSlotWhileRetainingAuditRecord() throws Exception {
        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-401")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(studyRoom.getId(), tomorrow.atTime(13, 0), tomorrow.atTime(14, 0))))
                .andExpect(status().isCreated());

        List<Reservation> created = reservationRepository.findByRoomId(studyRoom.getId());
        assertThat(created).hasSize(1);
        Long reservationId = created.getFirst().getId();

        mockMvc.perform(delete("/api/reservations/{id}", reservationId)
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(reservationId))
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "13:00")
                        .param("end", "14:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", contains("LAB-201", "SR-101")));

        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .param("roomId", studyRoom.getId().toString())
                        .param("status", "CANCELLED")
                        .param("date", tomorrow.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(reservationId))
                .andExpect(jsonPath("$[0].status").value("CANCELLED"));
    }

    @Test
    void adminRoomStatusRejectsMalformedBooleanWithoutLeakingInternalTypes() throws Exception {
        mockMvc.perform(patch("/api/admin/rooms/{id}/status", activeLab.getId())
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": \"yes\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.path").value("/api/admin/rooms/" + activeLab.getId() + "/status"))
                .andExpect(content().string(not(containsString("java.lang"))))
                .andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("com.campus"))));

        assertThat(roomRepository.findById(activeLab.getId()).orElseThrow().isActive()).isTrue();
    }

    @Test
    void studentCannotAccessAdminEndpointsAndInactiveSeedRoomRemainsUnbookable() throws Exception {
        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "student-501")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(patch("/api/admin/rooms/{id}/status", inactiveLab.getId())
                        .header("X-User-Id", "student-501")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": true}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        assertThat(roomRepository.findById(inactiveLab.getId()).orElseThrow().isActive()).isFalse();

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-501")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(inactiveLab.getId(), tomorrow.atTime(9, 0), tomorrow.atTime(10, 0))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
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