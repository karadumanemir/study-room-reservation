package com.campus.reservation.service;

import com.campus.reservation.domain.Reservation;
import com.campus.reservation.domain.ReservationStatus;
import com.campus.reservation.domain.Room;
import com.campus.reservation.domain.RoomType;
import com.campus.reservation.domain.UserRole;
import com.campus.reservation.exception.BadRequestException;
import com.campus.reservation.exception.ConflictException;
import com.campus.reservation.exception.ForbiddenException;
import com.campus.reservation.exception.ResourceNotFoundException;
import com.campus.reservation.repository.ReservationRepository;
import com.campus.reservation.repository.RoomRepository;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles reservation creation by coordinating authentication checks,
 * opening-hours/duration validation (SYS-01, SYS-02), room locking and status checks (SYS-03, SYS-07),
 * and overlap detection (SYS-06).
 */
@Service
public class ReservationService {

    private static final String MISSING_AUTH_HEADERS_MESSAGE = "Missing or blank authentication headers";
    public static final int MAX_USER_ID_LENGTH = 64;

    private final RoomRepository roomRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationTimeValidator timeValidator;
    private final ReservationOverlapValidator overlapValidator;

    public ReservationService(
            RoomRepository roomRepository,
            ReservationRepository reservationRepository,
            ReservationTimeValidator timeValidator,
            ReservationOverlapValidator overlapValidator
    ) {
        this.roomRepository = Objects.requireNonNull(roomRepository, "RoomRepository must not be null.");
        this.reservationRepository = Objects.requireNonNull(
                reservationRepository, "ReservationRepository must not be null.");
        this.timeValidator = Objects.requireNonNull(timeValidator, "ReservationTimeValidator must not be null.");
        this.overlapValidator = Objects.requireNonNull(
                overlapValidator, "ReservationOverlapValidator must not be null.");
    }

    @Transactional
    public Reservation createReservation(
            Long roomId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String rawUserId,
            String rawUserRole
    ) {
        CallerIdentity caller = authenticateCaller(rawUserId, rawUserRole);

        if (roomId == null) {
            throw new BadRequestException("Room ID must not be null.");
        }

        timeValidator.validate(startTime, endTime);

        Room room = lockActiveRoom(roomId);
        overlapValidator.validateNoOverlap(room.getId(), startTime, endTime);

        ReservationStatus initialStatus = resolveInitialStatus(room, caller);

        Reservation reservation = new Reservation(
                room.getId(),
                caller.userId(),
                startTime,
                endTime,
                initialStatus
        );
        return reservationRepository.save(reservation);
    }

    private ReservationStatus resolveInitialStatus(Room room, CallerIdentity caller) {
        if (room.getType() == RoomType.LABORATORY && caller.role() == UserRole.STUDENT) {
            return ReservationStatus.PENDING_APPROVAL;
        }
        return ReservationStatus.CONFIRMED;
    }

    private Room lockActiveRoom(Long roomId) {
        Room room = roomRepository.findByIdForUpdate(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + roomId));

        if (!room.isActive()) {
            throw new ConflictException("Room is inactive and cannot be reserved: " + room.getCode());
        }
        return room;
    }

    private CallerIdentity authenticateCaller(String rawUserId, String rawUserRole) {
        if (rawUserId == null || rawUserId.isBlank() || rawUserRole == null || rawUserRole.isBlank()) {
            throw new ForbiddenException(MISSING_AUTH_HEADERS_MESSAGE);
        }

        String trimmedUserId = rawUserId.trim();
        if (trimmedUserId.length() > MAX_USER_ID_LENGTH) {
            throw new BadRequestException("User ID must not exceed " + MAX_USER_ID_LENGTH + " characters.");
        }

        UserRole role;
        try {
            role = UserRole.valueOf(rawUserRole.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid user role: " + rawUserRole);
        }

        return new CallerIdentity(trimmedUserId, role);
    }

    private record CallerIdentity(String userId, UserRole role) {
    }
}