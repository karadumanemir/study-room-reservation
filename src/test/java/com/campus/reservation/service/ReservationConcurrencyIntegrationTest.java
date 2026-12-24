package com.campus.reservation.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.campus.reservation.domain.Reservation;
import com.campus.reservation.domain.Room;
import com.campus.reservation.domain.RoomType;
import com.campus.reservation.exception.ConflictException;
import com.campus.reservation.repository.ReservationRepository;
import com.campus.reservation.repository.RoomRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ReservationConcurrencyIntegrationTest {

    private static final int CONCURRENT_ROUNDS = 10;

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    private final List<Long> createdRoomIds = new ArrayList<>();

    @AfterEach
    void tearDown() {
        for (Long roomId : createdRoomIds) {
            reservationRepository.deleteAll(reservationRepository.findByRoomId(roomId));
            roomRepository.deleteById(roomId);
        }
        createdRoomIds.clear();
    }

    @Test
    void concurrentOverlappingReservations_forSameRoom_onlyOneSucceedsAndOneGetsConflict() throws Exception {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalDateTime startTime = tomorrow.atTime(10, 0);
        LocalDateTime endTime = tomorrow.atTime(11, 0);

        for (int round = 1; round <= CONCURRENT_ROUNDS; round++) {
            Room room = roomRepository.save(new Room(
                    "RES9-CONC-" + round,
                    "Concurrency Test Room " + round,
                    RoomType.STUDY_ROOM,
                    4,
                    true
            ));
            createdRoomIds.add(room.getId());

            ExecutorService executor = Executors.newFixedThreadPool(2);
            CountDownLatch readyLatch = new CountDownLatch(2);
            CountDownLatch startLatch = new CountDownLatch(1);

            AtomicInteger successCount = new AtomicInteger(0);
            AtomicInteger conflictCount = new AtomicInteger(0);
            List<Throwable> unexpectedErrors = new CopyOnWriteArrayList<>();

            try {
                Runnable request1 = () -> executeBooking(
                        room.getId(), startTime, endTime, "student-a",
                        readyLatch, startLatch, successCount, conflictCount, unexpectedErrors
                );
                Runnable request2 = () -> executeBooking(
                        room.getId(), startTime.plusMinutes(30), endTime.plusMinutes(30), "student-b",
                        readyLatch, startLatch, successCount, conflictCount, unexpectedErrors
                );

                Future<?> f1 = executor.submit(request1);
                Future<?> f2 = executor.submit(request2);

                assertTrue(readyLatch.await(5, TimeUnit.SECONDS), "Worker threads did not become ready in time");
                startLatch.countDown();

                f1.get(10, TimeUnit.SECONDS);
                f2.get(10, TimeUnit.SECONDS);
            } finally {
                executor.shutdownNow();
            }

            List<Reservation> persisted = reservationRepository.findByRoomId(room.getId());

            assertTrue(unexpectedErrors.isEmpty(),
                    "Round " + round + " threw unexpected errors: " + unexpectedErrors);
            assertEquals(1, successCount.get(),
                    "Round " + round + ": expected exactly 1 successful reservation");
            assertEquals(1, conflictCount.get(),
                    "Round " + round + ": expected exactly 1 ConflictException");
            assertEquals(1, persisted.size(),
                    "Round " + round + ": expected exactly 1 persisted reservation in DB");
        }
    }

    private void executeBooking(
            Long roomId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String userId,
            CountDownLatch readyLatch,
            CountDownLatch startLatch,
            AtomicInteger successCount,
            AtomicInteger conflictCount,
            List<Throwable> unexpectedErrors
    ) {
        readyLatch.countDown();
        try {
            startLatch.await(5, TimeUnit.SECONDS);
            reservationService.createReservation(roomId, startTime, endTime, userId, "STUDENT");
            successCount.incrementAndGet();
        } catch (ConflictException ex) {
            conflictCount.incrementAndGet();
        } catch (Throwable ex) {
            unexpectedErrors.add(ex);
        }
    }
}