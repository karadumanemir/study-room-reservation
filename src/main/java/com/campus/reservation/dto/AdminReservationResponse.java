package com.campus.reservation.dto;

import com.campus.reservation.domain.Reservation;
import com.campus.reservation.domain.ReservationStatus;
import java.time.LocalDateTime;

public record AdminReservationResponse(
        Long id,
        Long roomId,
        String userId,
        LocalDateTime startTime,
        LocalDateTime endTime,
        ReservationStatus status,
        LocalDateTime createdAt
) {
    public static AdminReservationResponse from(Reservation reservation) {
        return new AdminReservationResponse(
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