package com.campus.reservation.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@Transactional
class AdminControllerIntegrationTest {

    private static final LocalDate TEST_DATE = LocalDate.of(2026, 12, 24);
    private static final LocalDate NEXT_DATE = LocalDate.of(2026, 12, 25);

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    private MockMvc mockMvc;

    private Room studyRoom;
    private Room labRoom;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        reservationRepository.deleteAll();
        roomRepository.deleteAll();

        studyRoom = roomRepository.save(new Room("SR-101", "Study Room 101", RoomType.STUDY_ROOM, 6, true));
        labRoom = roomRepository.save(new Room("LAB-201", "AI Lab", RoomType.LABORATORY, 20, true));
    }

    @Test
    void shouldListAllReservationsSortedByStartTimeForAdmin() throws Exception {
        Reservation late = reservationRepository.save(new Reservation(
                labRoom.getId(), "student-03",
                NEXT_DATE.atTime(9, 0), NEXT_DATE.atTime(10, 0),
                ReservationStatus.CONFIRMED
        ));
        Reservation middle = reservationRepository.save(new Reservation(
                studyRoom.getId(), "student-02",
                TEST_DATE.atTime(14, 0), TEST_DATE.atTime(15, 0),
                ReservationStatus.CANCELLED
        ));
        Reservation earliest = reservationRepository.save(new Reservation(
                studyRoom.getId(), "student-01",
                TEST_DATE.atTime(9, 0), TEST_DATE.atTime(10, 0),
                ReservationStatus.COMPLETED
        ));

        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].id", contains(
                        earliest.getId().intValue(),
                        middle.getId().intValue(),
                        late.getId().intValue())))
                .andExpect(jsonPath("$[0].roomId").value(studyRoom.getId()))
                .andExpect(jsonPath("$[0].userId").value("student-01"))
                .andExpect(jsonPath("$[0].status").value("COMPLETED"))
                .andExpect(jsonPath("$[0].createdAt", notNullValue()))
                .andExpect(jsonPath("$[1].status").value("CANCELLED"))
                .andExpect(jsonPath("$[2].status").value("CONFIRMED"));
    }

    @Test
    void shouldFilterAdminReservationsByRoomStatusAndDate() throws Exception {
        Reservation srConfirmed = reservationRepository.save(new Reservation(
                studyRoom.getId(), "student-01",
                TEST_DATE.atTime(10, 0), TEST_DATE.atTime(11, 0),
                ReservationStatus.CONFIRMED
        ));
        Reservation srCancelled = reservationRepository.save(new Reservation(
                studyRoom.getId(), "student-02",
                TEST_DATE.atTime(12, 0), TEST_DATE.atTime(13, 0),
                ReservationStatus.CANCELLED
        ));
        Reservation labConfirmedNextDay = reservationRepository.save(new Reservation(
                labRoom.getId(), "student-03",
                NEXT_DATE.atTime(10, 0), NEXT_DATE.atTime(11, 0),
                ReservationStatus.CONFIRMED
        ));

        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .param("roomId", studyRoom.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(
                        srConfirmed.getId().intValue(),
                        srCancelled.getId().intValue())));

        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .param("status", "CANCELLED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(srCancelled.getId()));

        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .param("date", NEXT_DATE.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(labConfirmedNextDay.getId()));

        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .param("roomId", studyRoom.getId().toString())
                        .param("status", "CONFIRMED")
                        .param("date", TEST_DATE.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(srConfirmed.getId()));

        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .param("roomId", labRoom.getId().toString())
                        .param("date", TEST_DATE.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void shouldRejectStudentAndMissingAuthHeadersOnAdminReservations() throws Exception {
        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "student-01")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.path").value("/api/admin/reservations"))
                .andExpect(content().string(not(containsString("Exception"))));

        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "   "))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void shouldRejectMalformedRoleAndFilterParamsOnAdminReservations() throws Exception {
        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "GUEST"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .param("status", "UNKNOWN_STATUS"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get("/api/admin/reservations")
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .param("date", "24-12-2026"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldDeactivateAndReactivateRoomWhilePreservingConfirmedReservations() throws Exception {
        Reservation existingBooking = reservationRepository.save(new Reservation(
                labRoom.getId(), "student-01",
                LocalDateTime.of(2026, 12, 24, 14, 0),
                LocalDateTime.of(2026, 12, 24, 15, 0),
                ReservationStatus.CONFIRMED
        ));

        mockMvc.perform(patch("/api/admin/rooms/{id}/status", labRoom.getId())
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(labRoom.getId()))
                .andExpect(jsonPath("$.code").value("LAB-201"))
                .andExpect(jsonPath("$.active").value(false));

        assertThat(roomRepository.findById(labRoom.getId()).orElseThrow().isActive()).isFalse();
        List<Reservation> preserved = reservationRepository.findByRoomId(labRoom.getId());
        assertThat(preserved).hasSize(1);
        assertThat(preserved.getFirst().getId()).isEqualTo(existingBooking.getId());
        assertThat(preserved.getFirst().getStatus()).isEqualTo(ReservationStatus.CONFIRMED);

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", "2026-12-24")
                        .param("start", "16:00")
                        .param("end", "17:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", contains("SR-101")));

        mockMvc.perform(patch("/api/admin/rooms/{id}/status", labRoom.getId())
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(true));

        assertThat(roomRepository.findById(labRoom.getId()).orElseThrow().isActive()).isTrue();

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", "2026-12-24")
                        .param("start", "16:00")
                        .param("end", "17:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", contains("LAB-201", "SR-101")));
    }

    @Test
    void shouldRejectStudentMissingHeadersAndInvalidRoleOnRoomStatusPatchWithoutMutation() throws Exception {
        mockMvc.perform(patch("/api/admin/rooms/{id}/status", labRoom.getId())
                        .header("X-User-Id", "student-01")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": false}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(content().string(not(containsString("Exception"))));

        mockMvc.perform(patch("/api/admin/rooms/{id}/status", labRoom.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": false}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(patch("/api/admin/rooms/{id}/status", labRoom.getId())
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "MANAGER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": false}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        assertThat(roomRepository.findById(labRoom.getId()).orElseThrow().isActive()).isTrue();
    }

    @Test
    void shouldRejectInvalidPayloadAndUnknownRoomOnRoomStatusPatch() throws Exception {
        mockMvc.perform(patch("/api/admin/rooms/{id}/status", labRoom.getId())
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(patch("/api/admin/rooms/{id}/status", labRoom.getId())
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": null}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(patch("/api/admin/rooms/{id}/status", 999999L)
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": false}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message", containsString("Room")));
    }
}