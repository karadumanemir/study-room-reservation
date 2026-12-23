package com.campus.reservation.service;

import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

@Component
public class ReservationTimeValidator {

    private final Clock clock;

    public ReservationTimeValidator(Clock clock) {
        this.clock = clock;
    }

    public void validate(LocalDateTime startTime, LocalDateTime endTime) {
        // TODO (TDD-1 Green): Enforce SYS-01 (opening hours 08:00-20:00, same-day,
        // endTime > startTime, non-past startTime via clock) and SYS-02 (30-120 min).
    }
}