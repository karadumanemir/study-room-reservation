package com.campus.reservation.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.campus.reservation.domain.Room;
import com.campus.reservation.domain.RoomType;
import com.campus.reservation.repository.ReservationRepository;
import com.campus.reservation.repository.RoomRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ReservationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    private Room activeRoom;
    private Room inactiveRoom;
    private LocalDate tomorrow;

    @BeforeEach
    void setUp() {
        tomorrow = LocalDate.now().plusDays(1);
        activeRoom = roomRepository.save(new Room("RES6-SR-1", "RES-6 Study Room", RoomType.STUDY_ROOM, 4, true));
        inactiveRoom = roomRepository.save(new Room("RES6-LAB-1", "RES-6 Inactive Lab", RoomType.LABORATORY, 12, false));
    }

    @AfterEach
    void tearDown() {
        reservationRepository.deleteAll(reservationRepository.findByRoomId(activeRoom.getId()));
        reservationRepository.deleteAll(reservationRepository.findByRoomId(inactiveRoom.getId()));
        roomRepository.deleteById(activeRoom.getId());
        roomRepository.deleteById(inactiveRoom.getId());
    }

    @Test
    void createReservation_validRequest_returns201AndAllowsAdjacentSlot() throws Exception {
        LocalDateTime slot1Start = tomorrow.atTime(10, 0);
        LocalDateTime slot1End = tomorrow.atTime(11, 0);

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-101")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson(activeRoom.getId(), slot1Start, slot1End)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.roomId").value(activeRoom.getId()))
                .andExpect(jsonPath("$.userId").value("student-101"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        // Adjacent slot (11:00-12:00) must be allowed per half-open overlap rule.
        LocalDateTime slot2Start = tomorrow.atTime(11, 0);
        LocalDateTime slot2End = tomorrow.atTime(12, 0);

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-102")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson(activeRoom.getId(), slot2Start, slot2End)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void createReservation_outsideOpeningHours_returns400() throws Exception {
        LocalDateTime start = tomorrow.atTime(7, 30);
        LocalDateTime end = tomorrow.atTime(8, 30);

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-101")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson(activeRoom.getId(), start, end)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void createReservation_missingAuthHeaders_returns403() throws Exception {
        LocalDateTime start = tomorrow.atTime(10, 0);
        LocalDateTime end = tomorrow.atTime(11, 0);

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson(activeRoom.getId(), start, end)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void createReservation_nonExistentRoom_returns404() throws Exception {
        LocalDateTime start = tomorrow.atTime(10, 0);
        LocalDateTime end = tomorrow.atTime(11, 0);

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-101")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson(999999L, start, end)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void createReservation_inactiveRoom_returns409() throws Exception {
        LocalDateTime start = tomorrow.atTime(10, 0);
        LocalDateTime end = tomorrow.atTime(11, 0);

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-101")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson(inactiveRoom.getId(), start, end)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void createReservation_overlappingActiveReservation_returns409() throws Exception {
        LocalDateTime firstStart = tomorrow.atTime(13, 0);
        LocalDateTime firstEnd = tomorrow.atTime(14, 0);
        LocalDateTime overlappingStart = tomorrow.atTime(13, 30);
        LocalDateTime overlappingEnd = tomorrow.atTime(14, 30);

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-101")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson(activeRoom.getId(), firstStart, firstEnd)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/reservations")
                        .header("X-User-Id", "student-102")
                        .header("X-User-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson(activeRoom.getId(), overlappingStart, overlappingEnd)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    private String requestJson(Long roomId, LocalDateTime startTime, LocalDateTime endTime) {
        return """
                {
                  "roomId": %d,
                  "startTime": "%s",
                  "endTime": "%s"
                }
                """.formatted(roomId, startTime, endTime);
    }
}