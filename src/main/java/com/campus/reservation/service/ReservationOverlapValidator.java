package com.campus.reservation.service;

import com.campus.reservation.domain.ReservationStatus;
import com.campus.reservation.repository.ReservationRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ReservationOverlapValidator {

    public static final List<ReservationStatus> ACTIVE_STATUSES = List.of(ReservationStatus.CONFIRMED);

    private final ReservationRepository reservationRepository;

    public ReservationOverlapValidator(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    public boolean isOverlapping(
            LocalDateTime existingStart,
            LocalDateTime existingEnd,
            LocalDateTime requestedStart,
            LocalDateTime requestedEnd
    ) {
        throw new UnsupportedOperationException("TDD RED phase: not implemented yet");
    }

    public void validateNoOverlap(Long roomId, LocalDateTime startTime, LocalDateTime endTime) {
        throw new UnsupportedOperationException("TDD RED phase: not implemented yet");
    }
}