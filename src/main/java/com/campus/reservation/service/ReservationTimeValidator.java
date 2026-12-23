package com.campus.reservation.service;

import com.campus.reservation.exception.BadRequestException;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public class ReservationTimeValidator {

    public static final LocalTime OPENING_TIME = LocalTime.of(8, 0);
    public static final LocalTime CLOSING_TIME = LocalTime.of(20, 0);
    public static final Duration MIN_DURATION = Duration.ofMinutes(30);
    public static final Duration MAX_DURATION = Duration.ofMinutes(120);

    private final Clock clock;

    public ReservationTimeValidator(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "Clock must not be null.");
    }

    public void validate(LocalDateTime startTime, LocalDateTime endTime) {
        requirePresentTimestamps(startTime, endTime);
        validateTimeOrderAndSameDay(startTime, endTime);
        validateNotInPast(startTime);
        validateOperatingHours(startTime, endTime);
        validateDuration(startTime, endTime);
    }

    private void requirePresentTimestamps(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            throw new BadRequestException("Start time and end time must not be null.");
        }
    }

    private void validateTimeOrderAndSameDay(LocalDateTime startTime, LocalDateTime endTime) {
        if (!endTime.isAfter(startTime)) {
            throw new BadRequestException("End time must be after start time.");
        }
        if (!startTime.toLocalDate().equals(endTime.toLocalDate())) {
            throw new BadRequestException("Reservations must start and end on the same calendar day.");
        }
    }

    private void validateNotInPast(LocalDateTime startTime) {
        if (startTime.isBefore(LocalDateTime.now(clock))) {
            throw new BadRequestException("Reservation start time must not be in the past.");
        }
    }

    private void validateOperatingHours(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime.toLocalTime().isBefore(OPENING_TIME) || endTime.toLocalTime().isAfter(CLOSING_TIME)) {
            throw new BadRequestException("Reservations must be within operating hours (08:00-20:00).");
        }
    }

    private void validateDuration(LocalDateTime startTime, LocalDateTime endTime) {
        Duration duration = Duration.between(startTime, endTime);
        if (duration.compareTo(MIN_DURATION) < 0 || duration.compareTo(MAX_DURATION) > 0) {
            throw new BadRequestException("Reservation duration must be between 30 and 120 minutes.");
        }
    }
}