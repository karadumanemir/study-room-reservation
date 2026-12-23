package com.campus.reservation.dto;

import com.campus.reservation.domain.Room;
import com.campus.reservation.domain.RoomType;

public record RoomResponse(
        Long id,
        String code,
        String name,
        RoomType type,
        int capacity,
        boolean active
) {
    public static RoomResponse from(Room room) {
        return new RoomResponse(
                room.getId(),
                room.getCode(),
                room.getName(),
                room.getType(),
                room.getCapacity(),
                room.isActive()
        );
    }
}