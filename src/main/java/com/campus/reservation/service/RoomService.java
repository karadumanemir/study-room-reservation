package com.campus.reservation.service;

import com.campus.reservation.dto.RoomResponse;
import com.campus.reservation.repository.ReservationRepository;
import com.campus.reservation.repository.RoomRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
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
        throw new UnsupportedOperationException("TDD RED phase: not implemented yet");
    }

    public List<RoomResponse> findAvailableRooms(LocalDate date, LocalTime start, LocalTime end) {
        throw new UnsupportedOperationException("TDD RED phase: not implemented yet");
    }
}