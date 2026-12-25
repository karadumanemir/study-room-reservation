package com.campus.reservation.repository;

import com.campus.reservation.domain.Reservation;
import com.campus.reservation.domain.ReservationStatus;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Reservation r WHERE r.id = :id")
    Optional<Reservation> findByIdForUpdate(@Param("id") Long id);

    List<Reservation> findByRoomId(Long roomId);

    List<Reservation> findByUserId(String userId);

    List<Reservation> findByStatus(ReservationStatus status);

    @Query("""
            SELECT COUNT(r) > 0 FROM Reservation r
            WHERE r.roomId = :roomId
              AND r.status IN :statuses
              AND r.startTime < :endTime
              AND r.endTime > :startTime
            """)
    boolean existsOverlappingReservation(
            @Param("roomId") Long roomId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("statuses") Collection<ReservationStatus> statuses
    );

    @Query("""
            SELECT DISTINCT r.roomId FROM Reservation r
            WHERE r.status IN :statuses
              AND r.startTime < :endTime
              AND r.endTime > :startTime
            """)
    List<Long> findBusyRoomIds(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("statuses") Collection<ReservationStatus> statuses
    );

    @Query("""
            SELECT r FROM Reservation r
            WHERE (:roomId IS NULL OR r.roomId = :roomId)
              AND (:status IS NULL OR r.status = :status)
              AND (:dayStart IS NULL OR r.startTime >= :dayStart)
              AND (:dayEnd IS NULL OR r.startTime < :dayEnd)
            ORDER BY r.startTime ASC
            """)
    List<Reservation> findByAdminFilters(
            @Param("roomId") Long roomId,
            @Param("status") ReservationStatus status,
            @Param("dayStart") LocalDateTime dayStart,
            @Param("dayEnd") LocalDateTime dayEnd
    );
}