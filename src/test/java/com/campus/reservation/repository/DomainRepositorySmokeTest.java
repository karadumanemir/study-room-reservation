package com.campus.reservation.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.campus.reservation.domain.Reservation;
import com.campus.reservation.domain.ReservationStatus;
import com.campus.reservation.domain.Room;
import com.campus.reservation.domain.RoomType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class DomainRepositorySmokeTest {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Test
    void shouldPersistRoomsAndFindActiveAndLockedRoom() {
        Room activeRoom = roomRepository.save(new Room("SR-101", "Study Room 101", RoomType.STUDY_ROOM, 6, true));
        roomRepository.save(new Room("LAB-201", "AI Lab", RoomType.LABORATORY, 20, false));

        assertThat(roomRepository.findByActiveTrue()).extracting(Room::getCode).containsExactly("SR-101");
        assertThat(roomRepository.findByIdForUpdate(activeRoom.getId())).isPresent();
    }

    @Test
    void shouldDetectOverlappingSlotsAndAllowAdjacentOrCancelledSlots() {
        Room room = roomRepository.save(new Room("SR-102", "Study Room 102", RoomType.STUDY_ROOM, 4, true));
        LocalDate date = LocalDate.of(2026, 12, 24);

        reservationRepository.save(new Reservation(
                room.getId(),
                "student-1",
                date.atTime(10, 0),
                date.atTime(11, 0),
                ReservationStatus.CONFIRMED
        ));
        reservationRepository.save(new Reservation(
                room.getId(),
                "student-2",
                date.atTime(13, 0),
                date.atTime(14, 0),
                ReservationStatus.CANCELLED
        ));

        List<ReservationStatus> activeStatuses = List.of(ReservationStatus.CONFIRMED);

        assertThat(reservationRepository.existsOverlappingReservation(
                room.getId(), date.atTime(10, 30), date.atTime(11, 30), activeStatuses)).isTrue();
        assertThat(reservationRepository.existsOverlappingReservation(
                room.getId(), date.atTime(11, 0), date.atTime(12, 0), activeStatuses)).isFalse();
        assertThat(reservationRepository.existsOverlappingReservation(
                room.getId(), date.atTime(13, 0), date.atTime(14, 0), activeStatuses)).isFalse();
    }

    @Test
    void shouldFilterReservationsForAdmin() {
        Room room = roomRepository.save(new Room("LAB-202", "Networks Lab", RoomType.LABORATORY, 15, true));
        LocalDate targetDate = LocalDate.of(2026, 12, 24);

        reservationRepository.save(new Reservation(
                room.getId(), "student-1", targetDate.atTime(9, 0), targetDate.atTime(10, 0), ReservationStatus.CONFIRMED));
        reservationRepository.save(new Reservation(
                room.getId(), "student-2", targetDate.plusDays(1).atTime(9, 0), targetDate.plusDays(1).atTime(10, 0), ReservationStatus.CANCELLED));

        LocalDateTime dayStart = targetDate.atStartOfDay();
        LocalDateTime dayEnd = targetDate.plusDays(1).atStartOfDay();

        List<Reservation> filtered = reservationRepository.findByAdminFilters(
                room.getId(), ReservationStatus.CONFIRMED, dayStart, dayEnd);

        assertThat(filtered).hasSize(1);
        assertThat(filtered.get(0).getUserId()).isEqualTo("student-1");
    }
}