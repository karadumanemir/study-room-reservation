package com.campus.reservation.service;

import com.campus.reservation.domain.ReservationStatus;
import com.campus.reservation.exception.ConflictException;
import com.campus.reservation.repository.ReservationRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;

/**
 * Centralizes strict half-open interval overlap checks ([start, end)) for active reservations.
 */
@Component
public class ReservationOverlapValidator {

    // Single source of truth for active blocking statuses (CONFIRMED + CR-01 PENDING_APPROVAL).
    public static final List<ReservationStatus> ACTIVE_STATUSES =
            List.of(ReservationStatus.CONFIRMED, ReservationStatus.PENDING_APPROVAL);

    private final ReservationRepository reservationRepository;

    public ReservationOverlapValidator(ReservationRepository reservationRepository) {
        this.reservationRepository = Objects.requireNonNull(
                reservationRepository, "ReservationRepository must not be null.");
    }

    public boolean isOverlapping(
            LocalDateTime existingStart,
            LocalDateTime existingEnd,
            LocalDateTime requestedStart,
            LocalDateTime requestedEnd
    ) {
        Objects.requireNonNull(existingStart, "existingStart must not be null.");
        Objects.requireNonNull(existingEnd, "existingEnd must not be null.");
        Objects.requireNonNull(requestedStart, "requestedStart must not be null.");
        Objects.requireNonNull(requestedEnd, "requestedEnd must not be null.");
        return existingStart.isBefore(requestedEnd) && existingEnd.isAfter(requestedStart);
    }

    public void validateNoOverlap(Long roomId, LocalDateTime startTime, LocalDateTime endTime) {
        Objects.requireNonNull(roomId, "roomId must not be null.");
        Objects.requireNonNull(startTime, "startTime must not be null.");
        Objects.requireNonNull(endTime, "endTime must not be null.");

        boolean hasOverlap = reservationRepository.existsOverlappingReservation(
                roomId,
                startTime,
                endTime,
                ACTIVE_STATUSES
        );
        if (hasOverlap) {
            throw new ConflictException("Room is already reserved for the requested time interval");
        }
    }
}