package com.campus.reservation.service;

import com.campus.reservation.domain.Reservation;
import com.campus.reservation.domain.ReservationStatus;
import com.campus.reservation.domain.UserRole;
import com.campus.reservation.exception.BadRequestException;
import com.campus.reservation.exception.ConflictException;
import com.campus.reservation.exception.ForbiddenException;
import com.campus.reservation.exception.ResourceNotFoundException;
import com.campus.reservation.repository.ReservationRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles reservation cancellation following the deterministic decision table
 * defined in {@code docs/SRS.md} (SYS-09, SYS-10, SYS-11, REV-03, and OQ-05).
 */
@Service
public class ReservationCancellationService {

    private static final String MISSING_AUTH_HEADERS_MESSAGE = "Missing or blank authentication headers";
    private static final String UNAUTHORIZED_CANCELLATION_MESSAGE =
            "You are not authorized to cancel this reservation";
    private static final Duration STUDENT_CANCELLATION_CUTOFF = Duration.ofMinutes(15);

    private final ReservationRepository reservationRepository;
    private final Clock clock;

    public ReservationCancellationService(ReservationRepository reservationRepository, Clock clock) {
        this.reservationRepository = Objects.requireNonNull(
                reservationRepository, "ReservationRepository must not be null.");
        this.clock = Objects.requireNonNull(clock, "Clock must not be null.");
    }

    /**
     * Soft-cancels an active reservation by transitioning its status to {@link ReservationStatus#CANCELLED},
     * preserving the record for administrative audit while immediately releasing the time slot.
     */
    @Transactional
    public Reservation cancelReservation(Long reservationId, String userId, String userRole) {
        CallerIdentity caller = authenticateCaller(userId, userRole);

        Reservation reservation = reservationRepository.findByIdForUpdate(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + reservationId));

        authorizeCancellation(caller, reservation);
        ensureCancellableState(reservation);
        enforceStudentCancellationCutoff(caller, reservation);

        reservation.setStatus(ReservationStatus.CANCELLED);
        return reservationRepository.save(reservation);
    }

    private CallerIdentity authenticateCaller(String rawUserId, String rawUserRole) {
        if (rawUserId == null || rawUserId.isBlank() || rawUserRole == null || rawUserRole.isBlank()) {
            throw new ForbiddenException(MISSING_AUTH_HEADERS_MESSAGE);
        }

        UserRole role;
        try {
            role = UserRole.valueOf(rawUserRole.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid user role: " + rawUserRole);
        }

        return new CallerIdentity(rawUserId.trim(), role);
    }

    private void authorizeCancellation(CallerIdentity caller, Reservation reservation) {
        if (caller.role() != UserRole.ADMIN && !caller.userId().equals(reservation.getUserId())) {
            throw new ForbiddenException(UNAUTHORIZED_CANCELLATION_MESSAGE);
        }
    }

    private void ensureCancellableState(Reservation reservation) {
        if (!ReservationOverlapValidator.ACTIVE_STATUSES.contains(reservation.getStatus())) {
            throw new ConflictException(
                    "Reservation cannot be cancelled from status: " + reservation.getStatus()
            );
        }
    }

    private void enforceStudentCancellationCutoff(CallerIdentity caller, Reservation reservation) {
        if (caller.role() != UserRole.STUDENT) {
            return;
        }
        LocalDateTime cutoffTime = reservation.getStartTime().minus(STUDENT_CANCELLATION_CUTOFF);
        if (LocalDateTime.now(clock).isAfter(cutoffTime)) {
            throw new ConflictException(
                    "Students cannot cancel a reservation within 15 minutes of its start time"
            );
        }
    }

    private record CallerIdentity(String userId, UserRole role) {
    }
}
