package com.campus.reservation.service;

import com.campus.reservation.dto.RoomResponse;
import com.campus.reservation.exception.BadRequestException;
import com.campus.reservation.repository.ReservationRepository;
import com.campus.reservation.repository.RoomRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final ReservationRepository reservationRepository;

    public RoomService(RoomRepository roomRepository, ReservationRepository reservationRepository) {
        this.roomRepository = roomRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<RoomResponse> listAllRooms() {
        return roomRepository.findAll().stream()
                .map(RoomResponse::from)
                .toList();
    }

    public List<RoomResponse> findAvailableRooms(LocalDate date, LocalTime start, LocalTime end) {
        if (date == null || start == null || end == null || !end.isAfter(start)) {
            throw new BadRequestException("End time must be after start time");
        }

        LocalDateTime startTime = date.atTime(start);
        LocalDateTime endTime = date.atTime(end);

        Set<Long> busyRoomIds = new HashSet<>(reservationRepository.findBusyRoomIds(
                startTime,
                endTime,
                ReservationOverlapValidator.ACTIVE_STATUSES
        ));

        return roomRepository.findByActiveTrue().stream()
                .filter(room -> !busyRoomIds.contains(room.getId()))
                .map(RoomResponse::from)
                .toList();
    }
}