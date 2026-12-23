package com.campus.reservation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.campus.reservation.domain.Room;
import com.campus.reservation.domain.RoomType;
import com.campus.reservation.dto.RoomResponse;
import com.campus.reservation.exception.BadRequestException;
import com.campus.reservation.repository.ReservationRepository;
import com.campus.reservation.repository.RoomRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class RoomServiceTest {

    private static final LocalDate TEST_DATE = LocalDate.of(2026, 12, 24);

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private RoomService roomService;

    @Test
    void shouldReturnCatalogSortedByRoomCode() {
        Room sr102 = createRoom(2L, "SR-102", "Study Room 102", RoomType.STUDY_ROOM, 4, true);
        Room lab201 = createRoom(3L, "LAB-201", "AI Lab", RoomType.LABORATORY, 20, false);
        Room sr101 = createRoom(1L, "SR-101", "Study Room 101", RoomType.STUDY_ROOM, 6, true);
        when(roomRepository.findAll()).thenReturn(List.of(sr102, lab201, sr101));

        List<RoomResponse> result = roomService.listAllRooms();

        assertThat(result).extracting(RoomResponse::code)
                .containsExactly("LAB-201", "SR-101", "SR-102");
    }

    @Test
    void shouldFilterOutBusyRoomsAndSortAvailableRoomsByCode() {
        Room sr102 = createRoom(2L, "SR-102", "Study Room 102", RoomType.STUDY_ROOM, 4, true);
        Room sr101 = createRoom(1L, "SR-101", "Study Room 101", RoomType.STUDY_ROOM, 6, true);
        Room lab201 = createRoom(3L, "LAB-201", "AI Lab", RoomType.LABORATORY, 20, true);

        when(reservationRepository.findBusyRoomIds(
                TEST_DATE.atTime(10, 0),
                TEST_DATE.atTime(11, 0),
                ReservationOverlapValidator.ACTIVE_STATUSES))
                .thenReturn(List.of(2L));
        when(roomRepository.findByActiveTrue()).thenReturn(List.of(sr102, sr101, lab201));

        List<RoomResponse> result = roomService.findAvailableRooms(
                TEST_DATE, LocalTime.of(10, 0), LocalTime.of(11, 0));

        assertThat(result).extracting(RoomResponse::code)
                .containsExactly("LAB-201", "SR-101");
    }

    @Test
    void shouldRejectNullDateOrTimeParametersWithoutQueryingRepositories() {
        assertThatThrownBy(() -> roomService.findAvailableRooms(null, LocalTime.of(10, 0), LocalTime.of(11, 0)))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> roomService.findAvailableRooms(TEST_DATE, null, LocalTime.of(11, 0)))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> roomService.findAvailableRooms(TEST_DATE, LocalTime.of(10, 0), null))
                .isInstanceOf(BadRequestException.class);

        verifyNoInteractions(roomRepository, reservationRepository);
    }

    @Test
    void shouldRejectEqualOrInvertedTimeWindowWithoutQueryingRepositories() {
        assertThatThrownBy(() -> roomService.findAvailableRooms(
                TEST_DATE, LocalTime.of(10, 0), LocalTime.of(10, 0)))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> roomService.findAvailableRooms(
                TEST_DATE, LocalTime.of(11, 0), LocalTime.of(10, 0)))
                .isInstanceOf(BadRequestException.class);

        verifyNoInteractions(roomRepository, reservationRepository);
    }

    private Room createRoom(Long id, String code, String name, RoomType type, int capacity, boolean active) {
        Room room = new Room(code, name, type, capacity, active);
        ReflectionTestUtils.setField(room, "id", id);
        return room;
    }
}