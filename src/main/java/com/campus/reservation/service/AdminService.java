package com.campus.reservation.service;

import com.campus.reservation.domain.ReservationStatus;
import com.campus.reservation.domain.Room;
import com.campus.reservation.domain.UserRole;
import com.campus.reservation.dto.AdminReservationResponse;
import com.campus.reservation.dto.RoomResponse;
import com.campus.reservation.exception.BadRequestException;
import com.campus.reservation.exception.ForbiddenException;
import com.campus.reservation.exception.ResourceNotFoundException;
import com.campus.reservation.repository.ReservationRepository;
import com.campus.reservation.repository.RoomRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;

    public AdminService(ReservationRepository reservationRepository, RoomRepository roomRepository) {
        this.reservationRepository = reservationRepository;
        this.roomRepository = roomRepository;
    }

    @Transactional(readOnly = true)
    public List<AdminReservationResponse> listReservations(
            String userId,
            String userRole,
            Long roomId,
            String statusParam,
            LocalDate date
    ) {
        requireAdmin(userId, userRole);

        ReservationStatus status = null;
        if (statusParam != null && !statusParam.isBlank()) {
            try {
                status = ReservationStatus.valueOf(statusParam.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ex) {
                throw new BadRequestException("Invalid reservation status: " + statusParam);
            }
        }

        LocalDateTime dayStart = (date != null) ? date.atStartOfDay() : null;
        LocalDateTime dayEnd = (date != null) ? date.plusDays(1).atStartOfDay() : null;

        return reservationRepository.findByAdminFilters(roomId, status, dayStart, dayEnd)
                .stream()
                .map(AdminReservationResponse::from)
                .toList();
    }

    @Transactional
    public RoomResponse updateRoomStatus(Long roomId, Boolean active, String userId, String userRole) {
        requireAdmin(userId, userRole);

        if (active == null) {
            throw new BadRequestException("Active status must not be null.");
        }

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + roomId));

        room.setActive(active);
        return RoomResponse.from(roomRepository.save(room));
    }

    private void requireAdmin(String rawUserId, String rawUserRole) {
        if (rawUserId == null || rawUserId.isBlank() || rawUserRole == null || rawUserRole.isBlank()) {
            throw new ForbiddenException("Missing or blank authentication headers");
        }

        UserRole role;
        try {
            role = UserRole.valueOf(rawUserRole.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid user role: " + rawUserRole);
        }

        if (role != UserRole.ADMIN) {
            throw new ForbiddenException("Admin role is required for this operation");
        }
    }
}