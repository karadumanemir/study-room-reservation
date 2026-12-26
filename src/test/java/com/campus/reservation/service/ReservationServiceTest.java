package com.campus.reservation.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.campus.reservation.domain.Reservation;
import com.campus.reservation.domain.ReservationStatus;
import com.campus.reservation.domain.Room;
import com.campus.reservation.domain.RoomType;
import com.campus.reservation.exception.BadRequestException;
import com.campus.reservation.exception.ConflictException;
import com.campus.reservation.exception.ForbiddenException;
import com.campus.reservation.exception.ResourceNotFoundException;
import com.campus.reservation.repository.ReservationRepository;
import com.campus.reservation.repository.RoomRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private ReservationTimeValidator timeValidator;

    @Mock
    private ReservationOverlapValidator overlapValidator;

    private ReservationService reservationService;

    private LocalDateTime validStart;
    private LocalDateTime validEnd;

    @BeforeEach
    void setUp() {
        reservationService = new ReservationService(
                roomRepository,
                reservationRepository,
                timeValidator,
                overlapValidator
        );
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        validStart = tomorrow.atTime(10, 0);
        validEnd = tomorrow.atTime(11, 0);
    }

    @Test
    void createReservation_whenValidRequest_persistsConfirmedReservation() {
        Room activeRoom = new Room("SR-101", "Study Room 101", RoomType.STUDY_ROOM, 4, true);
        activeRoom.setId(1L);

        when(roomRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(activeRoom));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation saved = invocation.getArgument(0);
            saved.setId(100L);
            return saved;
        });

        Reservation result = reservationService.createReservation(
                1L, validStart, validEnd, " student-1 ", "student");

        assertEquals(100L, result.getId());
        assertEquals(1L, result.getRoomId());
        assertEquals("student-1", result.getUserId());
        assertEquals(validStart, result.getStartTime());
        assertEquals(validEnd, result.getEndTime());
        assertEquals(ReservationStatus.CONFIRMED, result.getStatus());
        assertNotNull(result.getCreatedAt());

        verify(timeValidator).validate(validStart, validEnd);
        verify(overlapValidator).validateNoOverlap(1L, validStart, validEnd);
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void createReservation_whenAuthHeadersMissing_throwsForbidden() {
        assertThrows(ForbiddenException.class, () ->
                reservationService.createReservation(1L, validStart, validEnd, null, "STUDENT"));
        assertThrows(ForbiddenException.class, () ->
                reservationService.createReservation(1L, validStart, validEnd, "student-1", "  "));

        verify(reservationRepository, never()).save(any());
    }

    @Test
    void createReservation_whenUserRoleInvalid_throwsBadRequest() {
        assertThrows(BadRequestException.class, () ->
                reservationService.createReservation(1L, validStart, validEnd, "student-1", "GUEST"));

        verify(reservationRepository, never()).save(any());
    }

    @Test
    void createReservation_whenRoomIdNull_throwsBadRequest() {
        assertThrows(BadRequestException.class, () ->
                reservationService.createReservation(null, validStart, validEnd, "student-1", "STUDENT"));

        verify(reservationRepository, never()).save(any());
    }

    @Test
    void createReservation_whenTimeInvalid_propagatesBadRequest() {
        doThrow(new BadRequestException("Outside opening hours"))
                .when(timeValidator).validate(validStart, validEnd);

        assertThrows(BadRequestException.class, () ->
                reservationService.createReservation(1L, validStart, validEnd, "student-1", "STUDENT"));

        verify(roomRepository, never()).findByIdForUpdate(any());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void createReservation_whenRoomDoesNotExist_throwsNotFound() {
        when(roomRepository.findByIdForUpdate(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                reservationService.createReservation(999L, validStart, validEnd, "student-1", "STUDENT"));

        verify(reservationRepository, never()).save(any());
    }

    @Test
    void createReservation_whenRoomInactive_throwsConflict() {
        Room inactiveRoom = new Room("LAB-201", "Lab 201", RoomType.LABORATORY, 20, false);
        inactiveRoom.setId(2L);
        when(roomRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(inactiveRoom));

        assertThrows(ConflictException.class, () ->
                reservationService.createReservation(2L, validStart, validEnd, "student-1", "STUDENT"));

        verify(overlapValidator, never()).validateNoOverlap(any(), any(), any());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void createReservation_whenOverlappingReservationExists_throwsConflict() {
        Room activeRoom = new Room("SR-101", "Study Room 101", RoomType.STUDY_ROOM, 4, true);
        activeRoom.setId(1L);
        when(roomRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(activeRoom));
        doThrow(new ConflictException("Room is already reserved"))
                .when(overlapValidator).validateNoOverlap(1L, validStart, validEnd);

        assertThrows(ConflictException.class, () ->
                reservationService.createReservation(1L, validStart, validEnd, "student-1", "ADMIN"));

        verify(reservationRepository, never()).save(any());
    }

    @Test
    void createReservation_whenStudentBooksLaboratory_persistsPendingApproval() {
        Room activeLab = new Room("LAB-201", "Lab 201", RoomType.LABORATORY, 20, true);
        activeLab.setId(2L);
        when(roomRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(activeLab));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation saved = invocation.getArgument(0);
            saved.setId(101L);
            return saved;
        });

        Reservation result = reservationService.createReservation(
                2L, validStart, validEnd, "student-1", "STUDENT");

        assertEquals(ReservationStatus.PENDING_APPROVAL, result.getStatus());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void createReservation_whenAdminBooksLaboratory_persistsConfirmed() {
        Room activeLab = new Room("LAB-201", "Lab 201", RoomType.LABORATORY, 20, true);
        activeLab.setId(2L);
        when(roomRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(activeLab));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation saved = invocation.getArgument(0);
            saved.setId(102L);
            return saved;
        });

        Reservation result = reservationService.createReservation(
                2L, validStart, validEnd, "admin-1", "ADMIN");

        assertEquals(ReservationStatus.CONFIRMED, result.getStatus());
        verify(reservationRepository).save(any(Reservation.class));
    }
}