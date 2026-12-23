package com.campus.reservation.controller;

import com.campus.reservation.domain.Reservation;
import com.campus.reservation.service.ReservationCancellationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reservations")
public class ReservationCancellationController {

    private final ReservationCancellationService cancellationService;

    public ReservationCancellationController(ReservationCancellationService cancellationService) {
        this.cancellationService = cancellationService;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ReservationCancellationResponse> cancelReservation(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole
    ) {
        Reservation cancelled = cancellationService.cancelReservation(id, userId, userRole);
        if (cancelled == null) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.ok(ReservationCancellationResponse.from(cancelled));
    }
}
