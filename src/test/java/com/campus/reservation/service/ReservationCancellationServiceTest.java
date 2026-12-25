package com.campus.reservation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.campus.reservation.domain.Reservation;
import com.campus.reservation.domain.ReservationStatus;
import com.campus.reservation.exception.BadRequestException;
import com.campus.reservation.exception.ConflictException;
import com.campus.reservation.exception.ForbiddenException;
import com.campus.reservation.exception.ResourceNotFoundException;
import com.campus.reservation.repository.ReservationRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReservationCancellationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private ReservationCancellationService cancellationService;

    private Reservation confirmedReservation;

    @BeforeEach
    void setUp() {
        LocalDate date = LocalDate.of(2026, 12, 24);
        confirmedReservation = new Reservation(
                1L,
                "student-01",
                date.atTime(10, 0),
                date.atTime(11, 0),
                ReservationStatus.CONFIRMED
        );
        confirmedReservation.setId(10L);
    }

    @Test
    void shouldCancelConfirmedReservationWhenRequestedByOwner() {
        when(reservationRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(confirmedReservation));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

        Reservation result = cancellationService.cancelReservation(10L, "student-01", "STUDENT");

        assertThat(result.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        assertThat(result.getUserId()).isEqualTo("student-01");
        verify(reservationRepository).save(confirmedReservation);
    }

    @Test
    void shouldCancelAnyConfirmedReservationWhenRequestedByAdmin() {
        when(reservationRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(confirmedReservation));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

        Reservation result = cancellationService.cancelReservation(10L, "admin-01", "ADMIN");

        assertThat(result.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        verify(reservationRepository).save(confirmedReservation);
    }

    @Test
    void shouldRejectCancellationWithForbiddenWhenRequestedByDifferentStudent() {
        when(reservationRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(confirmedReservation));

        assertThatThrownBy(() -> cancellationService.cancelReservation(10L, "student-02", "STUDENT"))
                .isInstanceOf(ForbiddenException.class);

        assertThat(confirmedReservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
        verify(reservationRepository, never()).save(any());
    }

    @ParameterizedTest
    @CsvSource(value = {
            "NULL, STUDENT",
            "'', STUDENT",
            "'   ', STUDENT",
            "student-01, NULL",
            "student-01, ''",
            "student-01, '   '"
    }, nullValues = "NULL")
    void shouldRejectCancellationWithForbiddenWhenAuthHeadersAreMissingOrBlank(String userId, String userRole) {
        assertThatThrownBy(() -> cancellationService.cancelReservation(10L, userId, userRole))
                .isInstanceOf(ForbiddenException.class);

        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldRejectCancellationWithBadRequestWhenRoleIsUnrecognized() {
        assertThatThrownBy(() -> cancellationService.cancelReservation(10L, "student-01", "GUEST"))
                .isInstanceOf(BadRequestException.class);

        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldThrowNotFoundWhenReservationDoesNotExist() {
        when(reservationRepository.findByIdForUpdate(9999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cancellationService.cancelReservation(9999L, "student-01", "STUDENT"))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldRejectAlreadyCancelledReservationWithConflict() {
        confirmedReservation.setStatus(ReservationStatus.CANCELLED);
        when(reservationRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(confirmedReservation));

        assertThatThrownBy(() -> cancellationService.cancelReservation(10L, "student-01", "STUDENT"))
                .isInstanceOf(ConflictException.class);
        assertThatThrownBy(() -> cancellationService.cancelReservation(10L, "admin-01", "ADMIN"))
                .isInstanceOf(ConflictException.class);

        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldRejectCompletedReservationWithConflict() {
        confirmedReservation.setStatus(ReservationStatus.COMPLETED);
        when(reservationRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(confirmedReservation));

        assertThatThrownBy(() -> cancellationService.cancelReservation(10L, "student-01", "STUDENT"))
                .isInstanceOf(ConflictException.class);
        assertThatThrownBy(() -> cancellationService.cancelReservation(10L, "admin-01", "ADMIN"))
                .isInstanceOf(ConflictException.class);

        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldPrioritizeAuthorizationCheckOverStateCheckForUnauthorizedStudent() {
        confirmedReservation.setStatus(ReservationStatus.CANCELLED);
        when(reservationRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(confirmedReservation));

        assertThatThrownBy(() -> cancellationService.cancelReservation(10L, "student-02", "STUDENT"))
                .isInstanceOf(ForbiddenException.class);

        verify(reservationRepository, never()).save(any());
    }
}
