package com.campus.reservation.service;

import com.campus.reservation.domain.Room;
import com.campus.reservation.dto.RoomResponse;
import com.campus.reservation.exception.BadRequestException;
import com.campus.reservation.repository.ReservationRepository;
import com.campus.reservation.repository.RoomRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles room catalog listing and availability queries using active-status overlap filtering.
 */
@Service
@Transactional(readOnly = true)
public class RoomService {

    private static final Comparator<Room> BY_CODE = Comparator.comparing(Room::getCode);

    private final RoomRepository roomRepository;
    private final ReservationRepository reservationRepository;

    public RoomService(RoomRepository roomRepository, ReservationRepository reservationRepository) {
        this.roomRepository = Objects.requireNonNull(roomRepository, "RoomRepository must not be null.");
        this.reservationRepository = Objects.requireNonNull(
                reservationRepository, "ReservationRepository must not be null.");
    }

    public List<RoomResponse> listAllRooms() {
        return toSortedResponses(roomRepository.findAll());
    }

    public List<RoomResponse> findAvailableRooms(LocalDate date, LocalTime start, LocalTime end) {
        validateAvailabilityWindow(date, start, end);

        LocalDateTime startTime = date.atTime(start);
        LocalDateTime endTime = date.atTime(end);
        Set<Long> busyRoomIds = new HashSet<>(reservationRepository.findBusyRoomIds(
                startTime,
                endTime,
                ReservationOverlapValidator.ACTIVE_STATUSES
        ));

        List<Room> availableRooms = roomRepository.findByActiveTrue().stream()
                .filter(room -> !busyRoomIds.contains(room.getId()))
                .toList();
        return toSortedResponses(availableRooms);
    }

    private void validateAvailabilityWindow(LocalDate date, LocalTime start, LocalTime end) {
        if (date == null || start == null || end == null) {
            throw new BadRequestException("Date, start time, and end time are required.");
        }
        if (!end.isAfter(start)) {
            throw new BadRequestException("End time must be after start time.");
        }
    }

    private List<RoomResponse> toSortedResponses(List<Room> rooms) {
        return rooms.stream()
                .sorted(BY_CODE)
                .map(RoomResponse::from)
                .toList();
    }
}