package com.campus.reservation.nfr;

import static org.assertj.core.api.Assertions.assertThat;

import com.campus.reservation.domain.Reservation;
import com.campus.reservation.domain.ReservationStatus;
import com.campus.reservation.domain.Room;
import com.campus.reservation.domain.RoomType;
import com.campus.reservation.repository.ReservationRepository;
import com.campus.reservation.repository.RoomRepository;
import com.jayway.jsonpath.JsonPath;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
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
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class NfrVerificationIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private Clock clock;

    private HttpClient httpClient;
    private LocalDate tomorrow;

    @BeforeEach
    void setUp() {
        reservationRepository.deleteAll();
        roomRepository.deleteAll();
        httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        tomorrow = LocalDate.now(clock).plusDays(1);
    }

    @AfterEach
    void tearDown() {
        reservationRepository.deleteAll();
        roomRepository.deleteAll();
    }

    @Test
    void nfr01ShouldMeetInteractiveLatencyP95Under250MsWith50RoomsAnd1000Reservations() throws Exception {
        List<Room> rooms = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            rooms.add(new Room(
                    String.format("SR-NFR-%02d", i),
                    "NFR Study Room " + i,
                    RoomType.STUDY_ROOM,
                    6,
                    true
            ));
        }
        rooms = roomRepository.saveAll(rooms);

        List<Reservation> syntheticBookings = new ArrayList<>(1000);
        for (int r = 0; r < 50; r++) {
            Long roomId = rooms.get(r).getId();
            for (int dayOffset = 1; dayOffset <= 10; dayOffset++) {
                LocalDate futureDate = tomorrow.plusDays(dayOffset);
                syntheticBookings.add(new Reservation(
                        roomId,
                        "seed-user-" + r,
                        futureDate.atTime(8, 0),
                        futureDate.atTime(9, 0),
                        ReservationStatus.CONFIRMED
                ));
                syntheticBookings.add(new Reservation(
                        roomId,
                        "seed-user-" + r,
                        futureDate.atTime(9, 0),
                        futureDate.atTime(10, 0),
                        ReservationStatus.CONFIRMED
                ));
            }
        }
        reservationRepository.saveAll(syntheticBookings);
        assertThat(roomRepository.count()).isEqualTo(50);
        assertThat(reservationRepository.count()).isEqualTo(1000);

        // Warmup HTTP/JPA/Jackson paths before timing measurement
        String availUrl = baseUrl("/api/rooms/available?date=" + tomorrow + "&start=10:00&end=11:00");
        for (int w = 0; w < 3; w++) {
            HttpResponse<String> warm = sendGet(availUrl, null, null);
            assertThat(warm.statusCode()).isEqualTo(200);
        }
        HttpResponse<String> warmPost = sendPost(
                baseUrl("/api/reservations"),
                bookingJson(rooms.get(49).getId(), tomorrow.atTime(18, 0), tomorrow.atTime(19, 0)),
                "warmup-user",
                "STUDENT"
        );
        assertThat(warmPost.statusCode()).isEqualTo(201);

        // 20 concurrent GET /api/rooms/available requests
        List<Double> getLatenciesMs = new CopyOnWriteArrayList<>();
        List<Integer> getStatuses = new CopyOnWriteArrayList<>();
        runConcurrentBatch(20, idx -> {
            long startNs = System.nanoTime();
            HttpResponse<String> resp = sendGet(availUrl, null, null);
            double elapsedMs = (System.nanoTime() - startNs) / 1_000_000.0;
            getLatenciesMs.add(elapsedMs);
            getStatuses.add(resp.statusCode());
        });

        // 20 concurrent POST /api/reservations requests across 20 distinct rooms
        List<Double> postLatenciesMs = new CopyOnWriteArrayList<>();
        List<Integer> postStatuses = new CopyOnWriteArrayList<>();
        List<Room> finalRooms = rooms;
        runConcurrentBatch(20, idx -> {
            String payload = bookingJson(
                    finalRooms.get(idx).getId(),
                    tomorrow.atTime(14, 0),
                    tomorrow.atTime(15, 0)
            );
            long startNs = System.nanoTime();
            HttpResponse<String> resp = sendPost(
                    baseUrl("/api/reservations"),
                    payload,
                    "nfr-student-" + idx,
                    "STUDENT"
            );
            double elapsedMs = (System.nanoTime() - startNs) / 1_000_000.0;
            postLatenciesMs.add(elapsedMs);
            postStatuses.add(resp.statusCode());
        });

        double getP95 = percentile(getLatenciesMs, 95);
        double postP95 = percentile(postLatenciesMs, 95);
        long serverErrors = getStatuses.stream().filter(s -> s >= 500).count()
                + postStatuses.stream().filter(s -> s >= 500).count();

        System.out.printf(Locale.ROOT, 
                "[NFR-01] Dataset=50 rooms / 1000 reservations | GET(20 concurrent) p95=%.2f ms | POST(20 concurrent) p95=%.2f ms | 5xx=%d (Threshold: p95<=250 ms, 5xx=0)%n",
                getP95, postP95, serverErrors
        );

        assertThat(serverErrors).isZero();
        assertThat(getStatuses).hasSize(20).allMatch(code -> code == 200);
        assertThat(postStatuses).hasSize(20).allMatch(code -> code == 201);
        assertThat(getP95).isLessThanOrEqualTo(250.0);
        assertThat(postP95).isLessThanOrEqualTo(250.0);
    }

    @Test
    void nfr02ShouldGuaranteeZeroDoubleBookingsUnder10SimultaneousCompetingThreads() throws Exception {
        Room room = roomRepository.save(new Room("SR-NFR-LOCK", "Concurrency Room", RoomType.STUDY_ROOM, 6, true));
        LocalDateTime start = tomorrow.atTime(11, 0);
        LocalDateTime end = tomorrow.atTime(12, 0);

        List<Integer> statuses = new CopyOnWriteArrayList<>();
        runConcurrentBatch(10, idx -> {
            HttpResponse<String> resp = sendPost(
                    baseUrl("/api/reservations"),
                    bookingJson(room.getId(), start, end),
                    "contender-" + idx,
                    "STUDENT"
            );
            statuses.add(resp.statusCode());
        });

        long created = statuses.stream().filter(s -> s == 201).count();
        long conflicts = statuses.stream().filter(s -> s == 409).count();
        long persisted = reservationRepository.count();

        System.out.printf(Locale.ROOT, 
                "[NFR-02] Threads=10 | 201_Created=%d | 409_Conflict=%d | Persisted_Rows=%d (Threshold: 1x201, 9x409, 0 overlaps)%n",
                created, conflicts, persisted
        );

        assertThat(statuses).hasSize(10);
        assertThat(created).isEqualTo(1);
        assertThat(conflicts).isEqualTo(9);
        assertThat(persisted).isEqualTo(1);
    }

    @Test
    void nfr03ShouldExposeResponsiveSanitizedActuatorHealthEndpointUnder100Ms() throws Exception {
        String healthUrl = baseUrl("/actuator/health");

        // Warmup call
        HttpResponse<String> warmup = sendGet(healthUrl, null, null);
        assertThat(warmup.statusCode()).isEqualTo(200);

        List<Double> latenciesMs = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            long startNs = System.nanoTime();
            HttpResponse<String> resp = sendGet(healthUrl, null, null);
            double elapsedMs = (System.nanoTime() - startNs) / 1_000_000.0;
            latenciesMs.add(elapsedMs);

            assertThat(resp.statusCode()).isEqualTo(200);
            assertThat((String) JsonPath.read(resp.body(), "$.status")).isEqualTo("UP");
            // show-details=never prevents internal component/DB info exposure
            assertThat(resp.body()).doesNotContain("components");
            assertThat(resp.body()).doesNotContain("details");
            assertThat(resp.body()).doesNotContain("jdbc");
        }

        // Unexposed actuator endpoints must remain disabled (404)
        HttpResponse<String> envResp = sendGet(baseUrl("/actuator/env"), null, null);
        assertThat(envResp.statusCode()).isEqualTo(404);

        double p95 = percentile(latenciesMs, 95);
        System.out.printf(Locale.ROOT, 
                "[NFR-03] /actuator/health (10 probes) p95=%.2f ms | status=UP | details_hidden=true | /actuator/env=%d (Threshold: p95<=100 ms)%n",
                p95, envResp.statusCode()
        );

        assertThat(p95).isLessThanOrEqualTo(100.0);
    }

    @Test
    void nfr04ShouldEnforce100PercentAuthorizationRejectionWithZeroMutationsAndZeroStackTraces() throws Exception {
        Room room = roomRepository.save(new Room("SR-NFR-SEC", "Security Room", RoomType.STUDY_ROOM, 4, true));
        Reservation booking = reservationRepository.save(new Reservation(
                room.getId(),
                "owner-student",
                tomorrow.atTime(15, 0),
                tomorrow.atTime(16, 0),
                ReservationStatus.CONFIRMED
        ));

        String validBookingBody = bookingJson(room.getId(), tomorrow.atTime(16, 0), tomorrow.atTime(17, 0));
        String toggleBody = "{\"active\":false}";

        List<HttpResponse<String>> unauthorizedResponses = List.of(
                // POST /api/reservations without/blank headers
                sendPost(baseUrl("/api/reservations"), validBookingBody, null, null),
                sendPost(baseUrl("/api/reservations"), validBookingBody, "   ", "STUDENT"),
                // DELETE /api/reservations/{id} by non-owner STUDENT or missing/blank headers
                sendDelete(baseUrl("/api/reservations/" + booking.getId()), "other-student", "STUDENT"),
                sendDelete(baseUrl("/api/reservations/" + booking.getId()), null, null),
                sendDelete(baseUrl("/api/reservations/" + booking.getId()), "owner-student", " "),
                // GET /api/admin/reservations by STUDENT or missing/blank headers
                sendGet(baseUrl("/api/admin/reservations"), "owner-student", "STUDENT"),
                sendGet(baseUrl("/api/admin/reservations"), null, null),
                sendGet(baseUrl("/api/admin/reservations"), " ", "ADMIN"),
                // PATCH /api/admin/rooms/{id}/status by STUDENT or missing/blank headers
                sendPatch(baseUrl("/api/admin/rooms/" + room.getId() + "/status"), toggleBody, "owner-student", "STUDENT"),
                sendPatch(baseUrl("/api/admin/rooms/" + room.getId() + "/status"), toggleBody, null, null),
                sendPatch(baseUrl("/api/admin/rooms/" + room.getId() + "/status"), toggleBody, "admin-01", ""),
                // PATCH /api/admin/reservations/{id}/approve and /reject (CR-01) by STUDENT or missing headers
                sendPatch(baseUrl("/api/admin/reservations/" + booking.getId() + "/approve"), "", "owner-student", "STUDENT"),
                sendPatch(baseUrl("/api/admin/reservations/" + booking.getId() + "/approve"), "", null, null),
                sendPatch(baseUrl("/api/admin/reservations/" + booking.getId() + "/reject"), "", "owner-student", "STUDENT"),
                sendPatch(baseUrl("/api/admin/reservations/" + booking.getId() + "/reject"), "", null, null)
        );

        int forbiddenCount = 0;
        for (HttpResponse<String> resp : unauthorizedResponses) {
            assertThat(resp.statusCode()).isEqualTo(403);
            assertSanitizedErrorResponse(resp.body());
            forbiddenCount++;
        }

        // Verify zero unauthorized database mutations
        assertThat(reservationRepository.count()).isEqualTo(1);
        assertThat(reservationRepository.findById(booking.getId()))
                .get()
                .extracting(Reservation::getStatus)
                .isEqualTo(ReservationStatus.CONFIRMED);
        assertThat(roomRepository.findById(room.getId()))
                .get()
                .extracting(Room::isActive)
                .isEqualTo(true);

        System.out.printf(Locale.ROOT, 
                "[NFR-04] Unauthorized_Matrix=%d/%d rejected with 403 | Unauthorized_DB_Mutations=0 | StackTrace_Leaks=0 (Threshold: 100%% 403, 0 mutations, 0 leaks)%n",
                forbiddenCount, unauthorizedResponses.size()
        );
    }

    private void assertSanitizedErrorResponse(String body) {
        assertThat(body).isNotBlank();
        assertThat(body).doesNotContain("java.lang");
        assertThat(body).doesNotContain("Exception");
        assertThat(body).doesNotContain("com.campus");
        assertThat(body).doesNotContain("org.springframework");
        assertThat(body).doesNotContain("trace");
    }

    private void runConcurrentBatch(int threadCount, ThrowingIntConsumer task) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        List<Throwable> errors = new CopyOnWriteArrayList<>();
        try {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < threadCount; i++) {
                final int index = i;
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    try {
                        start.await(5, TimeUnit.SECONDS);
                        task.accept(index);
                    } catch (Throwable ex) {
                        errors.add(ex);
                    }
                }));
            }
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            for (Future<?> f : futures) {
                f.get(15, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdownNow();
            executor.awaitTermination(5, TimeUnit.SECONDS);
        }
        assertThat(errors).isEmpty();
    }

    private double percentile(List<Double> values, double percentile) {
        List<Double> sorted = new ArrayList<>(values);
        Collections.sort(sorted);
        int index = (int) Math.ceil((percentile / 100.0) * sorted.size()) - 1;
        return sorted.get(Math.max(0, Math.min(index, sorted.size() - 1)));
    }

    private String baseUrl(String path) {
        return "http://localhost:" + port + path;
    }

    private String bookingJson(Long roomId, LocalDateTime start, LocalDateTime end) {
        return String.format(
                "{\"roomId\":%d,\"startTime\":\"%s\",\"endTime\":\"%s\"}",
                roomId, start, end
        );
    }

    private HttpResponse<String> sendGet(String url, String userId, String role) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url)).GET();
        addAuthHeaders(builder, userId, role);
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> sendPost(String url, String body, String userId, String role) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body));
        addAuthHeaders(builder, userId, role);
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> sendPatch(String url, String body, String userId, String role) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(body));
        addAuthHeaders(builder, userId, role);
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> sendDelete(String url, String userId, String role) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url)).DELETE();
        addAuthHeaders(builder, userId, role);
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private void addAuthHeaders(HttpRequest.Builder builder, String userId, String role) {
        if (userId != null) {
            builder.header("X-User-Id", userId);
        }
        if (role != null) {
            builder.header("X-User-Role", role);
        }
    }

    @FunctionalInterface
    private interface ThrowingIntConsumer {
        void accept(int index) throws Exception;
    }
}