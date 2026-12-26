package com.campus.reservation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.campus.reservation.domain.ReservationStatus;
import com.campus.reservation.exception.ConflictException;
import com.campus.reservation.repository.ReservationRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReservationOverlapValidatorTest {

    private static final LocalDate TEST_DATE = LocalDate.of(2026, 12, 24);

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private ReservationOverlapValidator overlapValidator;

    @ParameterizedTest(name = "Existing 10:00-11:00 vs requested {0}-{1} -> overlap={2}")
    @CsvSource({
            "10:30, 11:30, true",
            "09:30, 10:30, true",
            "10:00, 11:00, true",
            "09:30, 11:30, true",
            "10:15, 10:45, true",
            "11:00, 12:00, false",
            "09:00, 10:00, false",
            "08:00, 09:00, false",
            "12:00, 13:00, false"
    })
    void shouldEvaluateStrictHalfOpenOverlapFormula(String reqStart, String reqEnd, boolean expectedOverlap) {
        LocalDateTime existingStart = TEST_DATE.atTime(10, 0);
        LocalDateTime existingEnd = TEST_DATE.atTime(11, 0);
        LocalDateTime requestedStart = TEST_DATE.atTime(LocalTime.parse(reqStart));
        LocalDateTime requestedEnd = TEST_DATE.atTime(LocalTime.parse(reqEnd));

        assertThat(overlapValidator.isOverlapping(existingStart, existingEnd, requestedStart, requestedEnd))
                .isEqualTo(expectedOverlap);
    }

    @Test
    void shouldIncludeConfirmedAndPendingApprovalAsActiveBlockingStatuses() {
        assertThat(ReservationOverlapValidator.ACTIVE_STATUSES)
                .containsExactly(ReservationStatus.CONFIRMED, ReservationStatus.PENDING_APPROVAL);
    }

    @Test
    void shouldThrowConflictExceptionWhenActiveOverlappingReservationExists() {
        LocalDateTime start = TEST_DATE.atTime(10, 30);
        LocalDateTime end = TEST_DATE.atTime(11, 30);

        when(reservationRepository.existsOverlappingReservation(
                1L, start, end, List.of(ReservationStatus.CONFIRMED, ReservationStatus.PENDING_APPROVAL)))
                .thenReturn(true);

        assertThatThrownBy(() -> overlapValidator.validateNoOverlap(1L, start, end))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already reserved");
    }

    @Test
    void shouldAllowAdjacentOrNonOverlappingSlotWhenOnlyActiveStatusesChecked() {
        LocalDateTime start = TEST_DATE.atTime(11, 0);
        LocalDateTime end = TEST_DATE.atTime(12, 0);

        when(reservationRepository.existsOverlappingReservation(
                1L, start, end, List.of(ReservationStatus.CONFIRMED, ReservationStatus.PENDING_APPROVAL)))
                .thenReturn(false);

        assertThatCode(() -> overlapValidator.validateNoOverlap(1L, start, end))
                .doesNotThrowAnyException();

        verify(reservationRepository).existsOverlappingReservation(
                1L, start, end, List.of(ReservationStatus.CONFIRMED, ReservationStatus.PENDING_APPROVAL));
    }
}