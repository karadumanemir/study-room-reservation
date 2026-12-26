package com.campus.reservation.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.campus.reservation.domain.Reservation;
import com.campus.reservation.domain.ReservationStatus;
import com.campus.reservation.domain.Room;
import com.campus.reservation.domain.RoomType;
import com.campus.reservation.repository.ReservationRepository;
import com.campus.reservation.repository.RoomRepository;
import com.campus.reservation.service.ReservationOverlapValidator;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@Transactional
class ReservationCancellationControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private Clock clock;

    private MockMvc mockMvc;
    private Room studyRoom;
    private Reservation activeReservation;
    private LocalDate targetDate;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        targetDate = LocalDate.now(clock).plusDays(1);
        studyRoom = roomRepository.save(new Room("SR-801", "Study Room 801", RoomType.STUDY_ROOM, 6, true));
        activeReservation = reservationRepository.save(new Reservation(
                studyRoom.getId(),
                "student-01",
                targetDate.atTime(10, 0),
                targetDate.atTime(11, 0),
                ReservationStatus.CONFIRMED
        ));
    }

    @Test
    void shouldReturn200PreserveAuditRecordAndReleaseSlotImmediatelyWhenOwnerCancels() throws Exception {
        LocalDateTime start = targetDate.atTime(10, 0);
        LocalDateTime end = targetDate.atTime(11, 0);
        List<ReservationStatus> activeStatuses = ReservationOverlapValidator.ACTIVE_STATUSES;

        assertThat(reservationRepository.existsOverlappingReservation(
                studyRoom.getId(), start, end, activeStatuses)).isTrue();
        assertThat(reservationRepository.findBusyRoomIds(start, end, activeStatuses))
                .contains(studyRoom.getId());

        mockMvc.perform(delete("/api/reservations/{id}", activeReservation.getId())
                        .header("X-User-Id", "student-01")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(activeReservation.getId()))
                .andExpect(jsonPath("$.roomId").value(studyRoom.getId()))
                .andExpect(jsonPath("$.userId").value("student-01"))
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty());

        // Slot is immediately released for overlap checks and availability queries (SYS-11)
        assertThat(reservationRepository.existsOverlappingReservation(
                studyRoom.getId(), start, end, activeStatuses)).isFalse();
        assertThat(reservationRepository.findBusyRoomIds(start, end, activeStatuses))
                .doesNotContain(studyRoom.getId());

        // Soft cancellation preserves the row for admin audit visibility
        List<Reservation> cancelledAuditRows = reservationRepository.findByAdminFilters(
                studyRoom.getId(),
                ReservationStatus.CANCELLED,
                targetDate.atStartOfDay(),
                targetDate.plusDays(1).atStartOfDay()
        );
        assertThat(cancelledAuditRows).hasSize(1);
        assertThat(cancelledAuditRows.get(0).getId()).isEqualTo(activeReservation.getId());
    }

    @Test
    void shouldReturn200AndReleaseSlotWhenAdminCancelsAnotherUsersReservation() throws Exception {
        mockMvc.perform(delete("/api/reservations/{id}", activeReservation.getId())
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(activeReservation.getId()))
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        assertThat(reservationRepository.existsOverlappingReservation(
                studyRoom.getId(),
                targetDate.atTime(10, 0),
                targetDate.atTime(11, 0),
                ReservationOverlapValidator.ACTIVE_STATUSES
        )).isFalse();
    }

    @Test
    void shouldReturn403WithoutStackTraceWhenDifferentStudentAttemptsCancel() throws Exception {
        MvcResult result = mockMvc.perform(delete("/api/reservations/{id}", activeReservation.getId())
                        .header("X-User-Id", "student-02")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.path").value("/api/reservations/" + activeReservation.getId()))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andReturn();

        assertThat(result.getResponse().getContentAsString()).doesNotContain("Exception", "at com.campus");
        assertThat(reservationRepository.findById(activeReservation.getId()))
                .get()
                .extracting(Reservation::getStatus)
                .isEqualTo(ReservationStatus.CONFIRMED);
    }

    @Test
    void shouldReturn403WhenRequiredAuthHeadersAreMissing() throws Exception {
        mockMvc.perform(delete("/api/reservations/{id}", activeReservation.getId()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(delete("/api/reservations/{id}", activeReservation.getId())
                        .header("X-User-Id", "student-01"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void shouldReturn400WhenUserRoleIsInvalidOrPathIdIsNonNumeric() throws Exception {
        mockMvc.perform(delete("/api/reservations/{id}", activeReservation.getId())
                        .header("X-User-Id", "student-01")
                        .header("X-User-Role", "GUEST"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(delete("/api/reservations/not-a-number")
                        .header("X-User-Id", "student-01")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldReturn404WhenReservationIdDoesNotExist() throws Exception {
        mockMvc.perform(delete("/api/reservations/{id}", 999999L)
                        .header("X-User-Id", "student-01")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/api/reservations/999999"));
    }

    @Test
    void shouldReturn409WhenCancellingAlreadyCancelledOrCompletedReservation() throws Exception {
        activeReservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(activeReservation);

        mockMvc.perform(delete("/api/reservations/{id}", activeReservation.getId())
                        .header("X-User-Id", "student-01")
                        .header("X-User-Role", "STUDENT"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        Reservation completed = reservationRepository.save(new Reservation(
                studyRoom.getId(),
                "student-01",
                targetDate.atTime(12, 0),
                targetDate.atTime(13, 0),
                ReservationStatus.COMPLETED
        ));

        mockMvc.perform(delete("/api/reservations/{id}", completed.getId())
                        .header("X-User-Id", "admin-01")
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}
