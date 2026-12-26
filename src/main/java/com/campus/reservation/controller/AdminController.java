package com.campus.reservation.controller;

import com.campus.reservation.dto.AdminReservationResponse;
import com.campus.reservation.dto.RoomResponse;
import com.campus.reservation.dto.RoomStatusUpdateRequest;
import com.campus.reservation.service.AdminService;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints restricted to ADMIN callers for reservation auditing and room status management.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = Objects.requireNonNull(adminService, "AdminService must not be null.");
    }

    @GetMapping("/reservations")
    public List<AdminReservationResponse> listReservations(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole,
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return adminService.listReservations(userId, userRole, roomId, status, date);
    }

    @PatchMapping("/rooms/{id}/status")
    public RoomResponse updateRoomStatus(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole,
            @RequestBody(required = false) RoomStatusUpdateRequest request
    ) {
        Boolean active = (request != null) ? request.active() : null;
        return adminService.updateRoomStatus(id, active, userId, userRole);
    }

    @PatchMapping("/reservations/{id}/approve")
    public AdminReservationResponse approveReservation(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole
    ) {
        return adminService.approveReservation(id, userId, userRole);
    }

    @PatchMapping("/reservations/{id}/reject")
    public AdminReservationResponse rejectReservation(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole
    ) {
        return adminService.rejectReservation(id, userId, userRole);
    }
}