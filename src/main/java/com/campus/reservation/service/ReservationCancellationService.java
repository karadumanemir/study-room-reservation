package com.campus.reservation.service;

import com.campus.reservation.domain.Reservation;
import com.campus.reservation.repository.ReservationRepository;
import org.springframework.stereotype.Service;

@Service
public class ReservationCancellationService {

    private final ReservationRepository reservationRepository;

    public ReservationCancellationService(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    public Reservation cancelReservation(Long reservationId, String userId, String userRole) {
        // Minimal TDD Red stub: returns existing record untouched without auth, state checks, or status update.
        return reservationRepository.findById(reservationId).orElse(null);
    }
}
