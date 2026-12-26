package com.campus.reservation.service;

import com.campus.reservation.domain.Reservation;
import com.campus.reservation.domain.ReservationStatus;
import com.campus.reservation.domain.Room;
import com.campus.reservation.domain.UserRole;
import com.campus.reservation.dto.AdminReservationResponse;
import com.campus.reservation.dto.RoomResponse;
import com.campus.reservation.exception.BadRequestException;
import com.campus.reservation.exception.ConflictException;
import com.campus.reservation.exception.ForbiddenException;
import com.campus.reservation.exception.ResourceNotFoundException;
import com.campus.reservation.repository.ReservationRepository;
import com.campus.reservation.repository.RoomRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles administrative reservation queries and room activation toggles
 * in compliance with SYS-07 (REV-01), SYS-08, SYS-12, NFR-04, and OQ-05.
 */
@Service
public class AdminService {

    private static final String MISSING_AUTH_HEADERS_MESSAGE = "Missing or blank authentication headers";
    private static final String ADMIN_ROLE_REQUIRED_MESSAGE = "Admin role is required for this operation";
    private static final String ACTIVE_FLAG_REQUIRED_MESSAGE = "Active status must not be null.";

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;

    public AdminService(ReservationRepository reservationRepository, RoomRepository roomRepository) {
        this.reservationRepository = Objects.requireNonNull(
                reservationRepository, "ReservationRepository must not be null.");
        this.roomRepository = Objects.requireNonNull(
                roomRepository, "RoomRepository must not be null.");
    }

    /**
     * Lists reservations filtered by optional roomId, status, and date,
     * ordered ascending by startTime for authenticated ADMIN callers.
     */
    @Transactional(readOnly = true)
    public List<AdminReservationResponse> listReservations(
            String userId,
            String userRole,
            Long roomId,
            String statusParam,
            LocalDate date
    ) {
        requireAdmin(userId, userRole);

        ReservationStatus status = parseStatus(statusParam);
        LocalDateTime dayStart = (date != null) ? date.atStartOfDay() : null;
        LocalDateTime dayEnd = (date != null) ? date.plusDays(1).atStartOfDay() : null;

        return reservationRepository.findByAdminFilters(roomId, status, dayStart, dayEnd)
                .stream()
                .map(AdminReservationResponse::from)
                .toList();
    }

    /**
     * Toggles a room's active status while preserving existing confirmed reservations (REV-01).
     */
    @Transactional
    public RoomResponse updateRoomStatus(Long roomId, Boolean active, String userId, String userRole) {
        requireAdmin(userId, userRole);

        if (active == null) {
            throw new BadRequestException(ACTIVE_FLAG_REQUIRED_MESSAGE);
        }

        Room room = roomRepository.findByIdForUpdate(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + roomId));

        room.setActive(active);
        return RoomResponse.from(roomRepository.save(room));
    }

    @Transactional
    public AdminReservationResponse approveReservation(Long reservationId, String userId, String userRole) {
        requireAdmin(userId, userRole);

        Reservation reservation = reservationRepository.findByIdForUpdate(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + reservationId));

        if (reservation.getStatus() != ReservationStatus.PENDING_APPROVAL) {
            throw new ConflictException(
                    "Only PENDING_APPROVAL reservations can be approved; current status: " + reservation.getStatus()
            );
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);
        return AdminReservationResponse.from(reservationRepository.save(reservation));
    }

    @Transactional
    public AdminReservationResponse rejectReservation(Long reservationId, String userId, String userRole) {
        requireAdmin(userId, userRole);

        Reservation reservation = reservationRepository.findByIdForUpdate(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + reservationId));

        if (reservation.getStatus() != ReservationStatus.PENDING_APPROVAL) {
            throw new ConflictException(
                    "Only PENDING_APPROVAL reservations can be rejected; current status: " + reservation.getStatus()
            );
        }

        reservation.setStatus(ReservationStatus.REJECTED);
        return AdminReservationResponse.from(reservationRepository.save(reservation));
    }

    private void requireAdmin(String rawUserId, String rawUserRole) {
        if (rawUserId == null || rawUserId.isBlank() || rawUserRole == null || rawUserRole.isBlank()) {
            throw new ForbiddenException(MISSING_AUTH_HEADERS_MESSAGE);
        }

        UserRole role;
        try {
            role = UserRole.valueOf(rawUserRole.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid user role: " + rawUserRole);
        }

        if (role != UserRole.ADMIN) {
            throw new ForbiddenException(ADMIN_ROLE_REQUIRED_MESSAGE);
        }
    }

    private ReservationStatus parseStatus(String rawStatus) {
        if (rawStatus == null || rawStatus.isBlank()) {
            return null;
        }

        try {
            return ReservationStatus.valueOf(rawStatus.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid reservation status: " + rawStatus);
        }
    }
}