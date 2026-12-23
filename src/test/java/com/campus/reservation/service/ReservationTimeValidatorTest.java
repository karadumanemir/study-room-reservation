package com.campus.reservation.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.campus.reservation.config.ClockConfig;
import com.campus.reservation.exception.BadRequestException;
import java.time.Clock;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ReservationTimeValidatorTest {

    // Fixed clock at 2026-12-24 07:00 (Europe/Istanbul) so 07:59 tests opening hours without triggering the past-time rule
    private static final LocalDateTime FIXED_NOW = LocalDateTime.of(2026, 12, 24, 7, 0);
    private static final Clock FIXED_CLOCK =
            Clock.fixed(FIXED_NOW.atZone(ClockConfig.CAMPUS_ZONE).toInstant(), ClockConfig.CAMPUS_ZONE);

    private ReservationTimeValidator validator;

    @BeforeEach
    void setUp() {
        validator = new ReservationTimeValidator(FIXED_CLOCK);
    }

    // --- Invalid Boundary Cases (SYS-01 & SYS-02 -> expects BadRequestException) ---

    @Test
    @DisplayName("SYS-01: Rejects booking starting before 08:00 (07:59-09:00)")
    void shouldRejectStartBeforeOpeningHours() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 24, 7, 59);
        LocalDateTime end = LocalDateTime.of(2026, 12, 24, 9, 0);

        assertThrows(BadRequestException.class, () -> validator.validate(start, end));
    }

    @Test
    @DisplayName("SYS-01: Rejects booking ending after 20:00 (19:00-20:01)")
    void shouldRejectEndAfterClosingHours() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 24, 19, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 24, 20, 1);

        assertThrows(BadRequestException.class, () -> validator.validate(start, end));
    }

    @Test
    @DisplayName("SYS-01: Rejects zero-minute booking (endTime == startTime)")
    void shouldRejectZeroDuration() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 24, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 24, 10, 0);

        assertThrows(BadRequestException.class, () -> validator.validate(start, end));
    }

    @Test
    @DisplayName("SYS-01: Rejects negative duration (-10 min, endTime < startTime)")
    void shouldRejectNegativeDuration() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 24, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 24, 9, 50);

        assertThrows(BadRequestException.class, () -> validator.validate(start, end));
    }

    @Test
    @DisplayName("SYS-01: Rejects cross-day overnight booking spanning midnight")
    void shouldRejectOvernightBooking() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 24, 23, 30);
        LocalDateTime end = LocalDateTime.of(2026, 12, 25, 0, 30);

        assertThrows(BadRequestException.class, () -> validator.validate(start, end));
    }

    @Test
    @DisplayName("SYS-01 (OQ-06): Rejects booking whose startTime is in the past relative to Clock")
    void shouldRejectPastStartTime() {
        Clock middayClock = Clock.fixed(
                LocalDateTime.of(2026, 12, 24, 10, 0).atZone(ClockConfig.CAMPUS_ZONE).toInstant(),
                ClockConfig.CAMPUS_ZONE);
        ReservationTimeValidator middayValidator = new ReservationTimeValidator(middayClock);

        // 09:59 is within valid operating hours and duration, but 1 minute in the past relative to 10:00
        LocalDateTime start = LocalDateTime.of(2026, 12, 24, 9, 59);
        LocalDateTime end = LocalDateTime.of(2026, 12, 24, 10, 59);

        assertThrows(BadRequestException.class, () -> middayValidator.validate(start, end));
    }

    @Test
    @DisplayName("SYS-01: Rejects null startTime or endTime")
    void shouldRejectNullTimestamps() {
        LocalDateTime validTime = LocalDateTime.of(2026, 12, 24, 10, 0);

        assertThrows(BadRequestException.class, () -> validator.validate(null, validTime));
        assertThrows(BadRequestException.class, () -> validator.validate(validTime, null));
    }

    @Test
    @DisplayName("SYS-02: Rejects duration shorter than 30 minutes (29 min)")
    void shouldRejectDurationBelowMinimum() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 24, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 24, 10, 29);

        assertThrows(BadRequestException.class, () -> validator.validate(start, end));
    }

    @Test
    @DisplayName("SYS-02: Rejects duration longer than 120 minutes (121 min)")
    void shouldRejectDurationAboveMaximum() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 24, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 24, 12, 1);

        assertThrows(BadRequestException.class, () -> validator.validate(start, end));
    }

    // --- Valid Boundary Cases (must not throw) ---

    @Test
    @DisplayName("SYS-01 & SYS-02: Accepts opening boundary with max duration (08:00-10:00, 120 min)")
    void shouldAcceptOpeningBoundaryMaxDuration() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 24, 8, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 24, 10, 0);

        assertDoesNotThrow(() -> validator.validate(start, end));
    }

    @Test
    @DisplayName("SYS-01 & SYS-02: Accepts closing boundary with max duration (18:00-20:00, 120 min)")
    void shouldAcceptClosingBoundaryMaxDuration() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 24, 18, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 24, 20, 0);

        assertDoesNotThrow(() -> validator.validate(start, end));
    }

    @Test
    @DisplayName("SYS-01 & SYS-02: Accepts exact minimum duration (08:00-08:30, 30 min)")
    void shouldAcceptExactMinimumDuration() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 24, 8, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 24, 8, 30);

        assertDoesNotThrow(() -> validator.validate(start, end));
    }

    @Test
    @DisplayName("SYS-01 & SYS-02: Accepts exact minimum duration at closing boundary (19:30-20:00)")
    void shouldAcceptExactMinimumDurationAtClosing() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 24, 19, 30);
        LocalDateTime end = LocalDateTime.of(2026, 12, 24, 20, 0);

        assertDoesNotThrow(() -> validator.validate(start, end));
    }

    @Test
    @DisplayName("SYS-01 (OQ-06): Accepts startTime equal to current Clock timestamp")
    void shouldAcceptStartTimeEqualToNow() {
        Clock tenAmClock = Clock.fixed(
                LocalDateTime.of(2026, 12, 24, 10, 0).atZone(ClockConfig.CAMPUS_ZONE).toInstant(),
                ClockConfig.CAMPUS_ZONE);
        ReservationTimeValidator tenAmValidator = new ReservationTimeValidator(tenAmClock);

        LocalDateTime start = LocalDateTime.of(2026, 12, 24, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 24, 11, 0);

        assertDoesNotThrow(() -> tenAmValidator.validate(start, end));
    }
}