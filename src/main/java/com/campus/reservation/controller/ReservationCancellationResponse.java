package com.campus.reservation.controller;

import com.campus.reservation.domain.Reservation;
import com.campus.reservation.domain.ReservationStatus;
import java.time.LocalDateTime;

public record ReservationCancellationResponse(
        Long id,
        Long roomId,
        String userId,
        LocalDateTime startTime,
        LocalDateTime endTime,
        ReservationStatus status,
        LocalDateTime createdAt
) {
    public static ReservationCancellationResponse from(Reservation reservation) {
        return new ReservationCancellationResponse(
                reservation.getId(),
                reservation.getRoomId(),
                reservation.getUserId(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                reservation.getStatus(),
                reservation.getCreatedAt()
        );
    }
}
