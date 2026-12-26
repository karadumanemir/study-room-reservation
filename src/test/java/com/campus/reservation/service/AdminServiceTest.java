package com.campus.reservation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.campus.reservation.domain.Reservation;
import com.campus.reservation.domain.ReservationStatus;
import com.campus.reservation.domain.Room;
import com.campus.reservation.domain.RoomType;
import com.campus.reservation.dto.AdminReservationResponse;
import com.campus.reservation.dto.RoomResponse;
import com.campus.reservation.exception.BadRequestException;
import com.campus.reservation.exception.ConflictException;
import com.campus.reservation.exception.ForbiddenException;
import com.campus.reservation.exception.ResourceNotFoundException;
import com.campus.reservation.repository.ReservationRepository;
import com.campus.reservation.repository.RoomRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    private static final LocalDate TEST_DATE = LocalDate.of(2026, 12, 24);

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private AdminService adminService;

    @Test
    void shouldNormalizeRoleAndStatusAndComputeFullDayBounds() {
        Reservation booking = new Reservation(
                3L,
                "student-01",
                LocalDateTime.of(2026, 12, 24, 10, 0),
                LocalDateTime.of(2026, 12, 24, 11, 0),
                ReservationStatus.CONFIRMED
        );
        booking.setId(42L);

        when(reservationRepository.findByAdminFilters(
                3L,
                ReservationStatus.CONFIRMED,
                TEST_DATE.atStartOfDay(),
                TEST_DATE.plusDays(1).atStartOfDay()))
                .thenReturn(List.of(booking));

        List<AdminReservationResponse> results = adminService.listReservations(
                "admin-01", " admin ", 3L, " confirmed ", TEST_DATE);

        assertThat(results).hasSize(1);
        assertThat(results.getFirst().id()).isEqualTo(42L);
        assertThat(results.getFirst().roomId()).isEqualTo(3L);
        assertThat(results.getFirst().userId()).isEqualTo("student-01");
        assertThat(results.getFirst().status()).isEqualTo(ReservationStatus.CONFIRMED);
    }

    @Test
    void shouldTreatBlankStatusFilterAsNullWithoutError() {
        when(reservationRepository.findByAdminFilters(null, null, null, null))
                .thenReturn(List.of());

        List<AdminReservationResponse> results = adminService.listReservations(
                "admin-01", "ADMIN", null, "   ", null);

        assertThat(results).isEmpty();
        verify(reservationRepository).findByAdminFilters(null, null, null, null);
    }

    @Test
    void shouldRejectNonAdminOrMissingHeadersWithoutQueryingRepositories() {
        assertThatThrownBy(() -> adminService.listReservations("student-01", "STUDENT", null, null, null))
                .isInstanceOf(ForbiddenException.class);
        assertThatThrownBy(() -> adminService.listReservations(null, "ADMIN", null, null, null))
                .isInstanceOf(ForbiddenException.class);
        assertThatThrownBy(() -> adminService.listReservations("admin-01", " ", null, null, null))
                .isInstanceOf(ForbiddenException.class);

        verifyNoInteractions(reservationRepository, roomRepository);
    }

    @Test
    void shouldRejectInvalidRoleOrStatusWithoutQueryingRepositories() {
        assertThatThrownBy(() -> adminService.listReservations("admin-01", "GUEST", null, null, null))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> adminService.listReservations("admin-01", "ADMIN", null, "BOGUS", null))
                .isInstanceOf(BadRequestException.class);

        verifyNoInteractions(reservationRepository, roomRepository);
    }

    @Test
    void shouldUpdateRoomStatusAndReturnMappedResponse() {
        Room lab = new Room("LAB-201", "AI Lab", RoomType.LABORATORY, 20, true);
        ReflectionTestUtils.setField(lab, "id", 3L);

        when(roomRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(lab));
        when(roomRepository.save(lab)).thenReturn(lab);

        RoomResponse response = adminService.updateRoomStatus(3L, false, "admin-01", "ADMIN");

        assertThat(response.id()).isEqualTo(3L);
        assertThat(response.code()).isEqualTo("LAB-201");
        assertThat(response.active()).isFalse();
        verify(roomRepository).save(lab);
    }

    @Test
    void shouldRejectNullActiveFlagAndMissingRoomOnStatusUpdate() {
        assertThatThrownBy(() -> adminService.updateRoomStatus(3L, null, "admin-01", "ADMIN"))
                .isInstanceOf(BadRequestException.class);
        verifyNoInteractions(roomRepository);

        when(roomRepository.findByIdForUpdate(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> adminService.updateRoomStatus(999L, false, "admin-01", "ADMIN"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldApproveAndRejectPendingReservationViaPessimisticLock() {
        Reservation pendingForApprove = new Reservation(
                3L, "student-01", TEST_DATE.atTime(10, 0), TEST_DATE.atTime(11, 0),
                ReservationStatus.PENDING_APPROVAL
        );
        pendingForApprove.setId(50L);
        when(reservationRepository.findByIdForUpdate(50L)).thenReturn(Optional.of(pendingForApprove));
        when(reservationRepository.save(pendingForApprove)).thenReturn(pendingForApprove);

        AdminReservationResponse approved = adminService.approveReservation(50L, "admin-01", "ADMIN");
        assertThat(approved.id()).isEqualTo(50L);
        assertThat(approved.status()).isEqualTo(ReservationStatus.CONFIRMED);

        Reservation pendingForReject = new Reservation(
                3L, "student-02", TEST_DATE.atTime(12, 0), TEST_DATE.atTime(13, 0),
                ReservationStatus.PENDING_APPROVAL
        );
        pendingForReject.setId(51L);
        when(reservationRepository.findByIdForUpdate(51L)).thenReturn(Optional.of(pendingForReject));
        when(reservationRepository.save(pendingForReject)).thenReturn(pendingForReject);

        AdminReservationResponse rejected = adminService.rejectReservation(51L, "admin-01", "ADMIN");
        assertThat(rejected.id()).isEqualTo(51L);
        assertThat(rejected.status()).isEqualTo(ReservationStatus.REJECTED);
    }

    @Test
    void shouldRejectNonAdminAndMissingHeadersOnApproveAndReject() {
        assertThatThrownBy(() -> adminService.approveReservation(50L, "student-01", "STUDENT"))
                .isInstanceOf(ForbiddenException.class);
        assertThatThrownBy(() -> adminService.rejectReservation(50L, null, "ADMIN"))
                .isInstanceOf(ForbiddenException.class);
        assertThatThrownBy(() -> adminService.approveReservation(50L, "admin-01", "GUEST"))
                .isInstanceOf(BadRequestException.class);

        verifyNoInteractions(reservationRepository, roomRepository);
    }

    @Test
    void shouldThrowNotFoundAndConflictForMissingOrNonPendingReservationsOnDecision() {
        when(reservationRepository.findByIdForUpdate(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> adminService.approveReservation(999L, "admin-01", "ADMIN"))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> adminService.rejectReservation(999L, "admin-01", "ADMIN"))
                .isInstanceOf(ResourceNotFoundException.class);

        Reservation confirmed = new Reservation(
                3L, "student-01", TEST_DATE.atTime(14, 0), TEST_DATE.atTime(15, 0),
                ReservationStatus.CONFIRMED
        );
        confirmed.setId(60L);
        when(reservationRepository.findByIdForUpdate(60L)).thenReturn(Optional.of(confirmed));

        assertThatThrownBy(() -> adminService.approveReservation(60L, "admin-01", "ADMIN"))
                .isInstanceOf(ConflictException.class);
        assertThatThrownBy(() -> adminService.rejectReservation(60L, "admin-01", "ADMIN"))
                .isInstanceOf(ConflictException.class);
    }
}