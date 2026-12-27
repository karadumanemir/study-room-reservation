package com.campus.reservation.repository;

import com.campus.reservation.domain.Reservation;
import com.campus.reservation.domain.ReservationStatus;
import jakarta.persistence.LockModeType;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository
        extends JpaRepository<Reservation, Long>, JpaSpecificationExecutor<Reservation> {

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

    default List<Reservation> findByAdminFilters(
            Long roomId,
            ReservationStatus status,
            LocalDateTime dayStart,
            LocalDateTime dayEnd
    ) {
        Specification<Reservation> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (roomId != null) {
                predicates.add(cb.equal(root.get("roomId"), roomId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (dayStart != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("startTime"), dayStart));
            }
            if (dayEnd != null) {
                predicates.add(cb.lessThan(root.get("startTime"), dayEnd));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        return findAll(spec, Sort.by(Sort.Direction.ASC, "startTime"));
    }
}