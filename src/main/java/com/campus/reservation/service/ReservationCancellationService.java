package com.campus.reservation.service;

import com.campus.reservation.domain.Reservation;
import com.campus.reservation.domain.ReservationStatus;
import com.campus.reservation.domain.UserRole;
import com.campus.reservation.exception.BadRequestException;
import com.campus.reservation.exception.ConflictException;
import com.campus.reservation.exception.ForbiddenException;
import com.campus.reservation.exception.ResourceNotFoundException;
import com.campus.reservation.repository.ReservationRepository;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservationCancellationService {

    private final ReservationRepository reservationRepository;

    public ReservationCancellationService(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public Reservation cancelReservation(Long reservationId, String userId, String userRole) {
        if (userId == null || userId.isBlank() || userRole == null || userRole.isBlank()) {
            throw new ForbiddenException("Missing or blank authentication headers");
        }

        UserRole role;
        try {
            role = UserRole.valueOf(userRole.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid user role: " + userRole);
        }

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + reservationId));

        String callerId = userId.trim();
        if (role != UserRole.ADMIN && !callerId.equals(reservation.getUserId())) {
            throw new ForbiddenException("You are not authorized to cancel this reservation");
        }

        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException(
                    "Reservation cannot be cancelled from status: " + reservation.getStatus()
            );
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        return reservationRepository.save(reservation);
    }
}
