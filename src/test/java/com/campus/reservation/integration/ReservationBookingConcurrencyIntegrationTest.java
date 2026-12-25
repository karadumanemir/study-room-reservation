package com.campus.reservation.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.campus.reservation.domain.Reservation;
import com.campus.reservation.domain.ReservationStatus;
import com.campus.reservation.domain.Room;
import com.campus.reservation.domain.RoomType;
import com.campus.reservation.repository.ReservationRepository;
import com.campus.reservation.repository.RoomRepository;
import com.jayway.jsonpath.JsonPath;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * Integration Test #1 (RES-17): End-to-end verification of POST /api/reservations
 * database persistence, availability synchronization, and deterministic single-burst
 * 10-concurrent-thread booking serialization (SYS-03, SYS-04, SYS-06, SYS-07, NFR-02, NFR-04).
 */
@SpringBootTest
class ReservationBookingConcurrencyIntegrationTest {

    private static final int CONCURRENT_THREADS = 10;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private Clock clock;

    private MockMvc mockMvc;
    private LocalDate tomorrow;
    private Room activeRoom;
    private Room inactiveRoom;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        reservationRepository.deleteAll();
        roomRepository.deleteAll();

        tomorrow = LocalDate.now(clock).plusDays(1);
        activeRoom = roomRepository.save(new Room("SR-101", "Study Room 101", RoomType.STUDY_ROOM, 6, true));
        inactiveRoom = roomRepository.save(new Room("SR-102", "Maintenance Room 102", RoomType.STUDY_ROOM, 4, false));
    }

    @AfterEach
    void tearDown() {
        reservationRepository.deleteAll();
        roomRepository.deleteAll();
    }

    @Test
    void shouldPersistConfirmedReservationUpdateAvailabilityAndAllowAdjacentSlot() throws Exception {
        LocalDateTime firstStart = tomorrow.atTime(10, 0);
        LocalDateTime firstEnd = tomorrow.atTime(11, 0);

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "10:00")
                        .param("end", "11:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItem("SR-101")))
                .andExpect(jsonPath("$[*].code", not(hasItem("SR-102"))));

        MvcResult createdResult = mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-01")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(activeRoom.getId(), firstStart, firstEnd)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.roomId").value(activeRoom.getId()))
                .andExpect(jsonPath("$.userId").value("student-01"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andReturn();

        Long createdId = ((Number) JsonPath.read(createdResult.getResponse().getContentAsString(), "$.id"))
                .longValue();

        Reservation persisted = reservationRepository.findById(createdId).orElseThrow();
        assertThat(persisted.getRoomId()).isEqualTo(activeRoom.getId());
        assertThat(persisted.getUserId()).isEqualTo("student-01");
        assertThat(persisted.getStartTime()).isEqualTo(firstStart);
        assertThat(persisted.getEndTime()).isEqualTo(firstEnd);
        assertThat(persisted.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "10:00")
                        .param("end", "11:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", not(hasItem("SR-101"))));

        // Adjacent slot (11:00-12:00) must be accepted without conflict (SYS-06).
        LocalDateTime adjacentStart = tomorrow.atTime(11, 0);
        LocalDateTime adjacentEnd = tomorrow.atTime(12, 0);

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-02")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(activeRoom.getId(), adjacentStart, adjacentEnd)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value("student-02"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        assertThat(reservationRepository.findAll()).hasSize(2);
    }

    @Test
    void shouldAllowExactlyOneBookingAndRejectNineWithConflictUnderTenConcurrentHttpRequests() throws Exception {
        LocalDateTime slotStart = tomorrow.atTime(13, 0);
        LocalDateTime slotEnd = tomorrow.atTime(14, 0);

        List<Integer> statusCodes = executeConcurrentBookingBurst(
                index -> bookingJson(activeRoom.getId(), slotStart, slotEnd)
        );

        long createdCount = statusCodes.stream().filter(code -> code == 201).count();
        long conflictCount = statusCodes.stream().filter(code -> code == 409).count();

        assertThat(statusCodes).hasSize(CONCURRENT_THREADS);
        assertThat(createdCount).isEqualTo(1);
        assertThat(conflictCount).isEqualTo(CONCURRENT_THREADS - 1);

        List<Reservation> persisted = reservationRepository.findAll();
        assertThat(persisted).hasSize(1);
        assertThat(persisted.get(0).getRoomId()).isEqualTo(activeRoom.getId());
        assertThat(persisted.get(0).getStartTime()).isEqualTo(slotStart);
        assertThat(persisted.get(0).getEndTime()).isEqualTo(slotEnd);
        assertThat(persisted.get(0).getStatus()).isEqualTo(ReservationStatus.CONFIRMED);

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", tomorrow.toString())
                        .param("start", "13:00")
                        .param("end", "14:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", not(hasItem("SR-101"))));
    }

    @Test
    void shouldPreventDoubleBookingAcrossStaggeredPartiallyOverlappingTenThreadBurst() throws Exception {
        // Every 60-minute interval [15:00+5i, 16:00+5i] for i=0..9 mutually overlaps [15:45, 16:00].
        List<Integer> statusCodes = executeConcurrentBookingBurst(index -> {
            LocalDateTime start = tomorrow.atTime(15, 0).plusMinutes(index * 5L);
            LocalDateTime end = start.plusMinutes(60);
            return bookingJson(activeRoom.getId(), start, end);
        });

        long createdCount = statusCodes.stream().filter(code -> code == 201).count();
        long conflictCount = statusCodes.stream().filter(code -> code == 409).count();

        assertThat(statusCodes).hasSize(CONCURRENT_THREADS);
        assertThat(createdCount).isEqualTo(1);
        assertThat(conflictCount).isEqualTo(CONCURRENT_THREADS - 1);

        List<Reservation> persisted = reservationRepository.findAll();
        assertThat(persisted).hasSize(1);
        assertThat(persisted.get(0).getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
    }

    @Test
    void shouldRejectUnauthorizedInvalidRoleInactiveAndMissingRoomWithoutPersistingRows() throws Exception {
        LocalDateTime start = tomorrow.atTime(16, 0);
        LocalDateTime end = tomorrow.atTime(17, 0);

        // Missing auth headers -> 403 Forbidden (OQ-05 / NFR-04)
        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(activeRoom.getId(), start, end)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("at com.campus"))));

        // Unrecognized role -> 400 Bad Request
        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-01")
                        .header("X-User-Role", "GUEST")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(activeRoom.getId(), start, end)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        // Non-existent room -> 404 Not Found (SYS-03)
        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-01")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(999999L, start, end)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        // Inactive room -> 409 Conflict (SYS-07)
        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-01")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(inactiveRoom.getId(), start, end)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        assertThat(reservationRepository.count()).isZero();
    }

    @Test
    void shouldRejectOverlengthUserIdHeaderWithBadRequestInsteadOfInternalServerError() throws Exception {
        LocalDateTime start = tomorrow.atTime(17, 0);
        LocalDateTime end = tomorrow.atTime(18, 0);
        String overlengthUserId = "u".repeat(65);

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", overlengthUserId)
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(activeRoom.getId(), start, end)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(content().string(not(containsString("java.lang"))))
                .andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("com.campus"))));

        assertThat(reservationRepository.count()).isZero();
    }

    private List<Integer> executeConcurrentBookingBurst(java.util.function.IntFunction<String> payloadFactory)
            throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(CONCURRENT_THREADS);
        CountDownLatch readyLatch = new CountDownLatch(CONCURRENT_THREADS);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<Integer>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < CONCURRENT_THREADS; i++) {
                final int threadIndex = i;
                final String userId = "student-%02d".formatted(i + 1);
                futures.add(executor.submit(() -> {
                    readyLatch.countDown();
                    assertThat(startLatch.await(5, TimeUnit.SECONDS)).isTrue();
                    MvcResult result = mockMvc.perform(post("/api/reservations")
                                    .header("X-User-Id", userId)
                                    .header("X-User-Role", "STUDENT")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(payloadFactory.apply(threadIndex)))
                            .andReturn();
                    return result.getResponse().getStatus();
                }));
            }

            assertThat(readyLatch.await(5, TimeUnit.SECONDS)).isTrue();
            startLatch.countDown();

            List<Integer> statusCodes = new ArrayList<>(CONCURRENT_THREADS);
            for (Future<Integer> future : futures) {
                statusCodes.add(future.get(15, TimeUnit.SECONDS));
            }
            return statusCodes;
        } finally {
            executor.shutdownNow();
            executor.awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    private String bookingJson(Long roomId, LocalDateTime startTime, LocalDateTime endTime) {
        return """
                {
                  "roomId": %d,
                  "startTime": "%s",
                  "endTime": "%s"
                }
                """.formatted(roomId, startTime, endTime);
    }
}