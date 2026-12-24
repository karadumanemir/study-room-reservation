package com.campus.reservation.controller;

import java.time.LocalDateTime;

public record CreateReservationRequest(
        Long roomId,
        LocalDateTime startTime,
        LocalDateTime endTime
) {
}