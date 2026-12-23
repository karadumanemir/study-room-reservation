package com.campus.reservation.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.contains;

import com.campus.reservation.domain.Reservation;
import com.campus.reservation.domain.ReservationStatus;
import com.campus.reservation.domain.Room;
import com.campus.reservation.domain.RoomType;
import com.campus.reservation.repository.ReservationRepository;
import com.campus.reservation.repository.RoomRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@Transactional
class RoomControllerIntegrationTest {

    private static final LocalDate TEST_DATE = LocalDate.of(2026, 12, 24);

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        reservationRepository.deleteAll();
        roomRepository.deleteAll();
    }

    @Test
    void shouldReturnFullRoomCatalogIncludingActiveFlag() throws Exception {
        roomRepository.save(new Room("SR-101", "Study Room 101", RoomType.STUDY_ROOM, 6, true));
        roomRepository.save(new Room("LAB-201", "AI Lab", RoomType.LABORATORY, 20, false));

        mockMvc.perform(get("/api/rooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].code", containsInAnyOrder("SR-101", "LAB-201")))
                .andExpect(jsonPath("$[?(@.code=='LAB-201')].active", contains(false)));
    }

    @Test
    void shouldExcludeBusyAndInactiveRoomsFromAvailability() throws Exception {
        Room busyRoom = roomRepository.save(new Room("SR-101", "Study Room 101", RoomType.STUDY_ROOM, 6, true));
        roomRepository.save(new Room("SR-102", "Study Room 102", RoomType.STUDY_ROOM, 4, true));
        roomRepository.save(new Room("LAB-201", "AI Lab", RoomType.LABORATORY, 20, false));

        reservationRepository.save(new Reservation(
                busyRoom.getId(), "student-1",
                TEST_DATE.atTime(10, 0), TEST_DATE.atTime(11, 0),
                ReservationStatus.CONFIRMED
        ));

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", "2026-12-24")
                        .param("start", "10:30")
                        .param("end", "11:30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].code").value("SR-102"));
    }

    @Test
    void shouldIncludeRoomWhenExistingReservationIsCancelledOrAdjacent() throws Exception {
        Room room = roomRepository.save(new Room("SR-101", "Study Room 101", RoomType.STUDY_ROOM, 6, true));

        reservationRepository.save(new Reservation(
                room.getId(), "student-1",
                TEST_DATE.atTime(10, 0), TEST_DATE.atTime(11, 0),
                ReservationStatus.CONFIRMED
        ));
        reservationRepository.save(new Reservation(
                room.getId(), "student-2",
                TEST_DATE.atTime(14, 0), TEST_DATE.atTime(15, 0),
                ReservationStatus.CANCELLED
        ));

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", "2026-12-24")
                        .param("start", "11:00")
                        .param("end", "12:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].code").value("SR-101"));

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", "2026-12-24")
                        .param("start", "14:00")
                        .param("end", "15:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].code").value("SR-101"));
    }

    @Test
    void shouldRejectInvalidRangeOrMalformedDateWithBadRequest() throws Exception {
        mockMvc.perform(get("/api/rooms/available")
                        .param("date", "2026-12-24")
                        .param("start", "11:00")
                        .param("end", "10:00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", "2026-12-24")
                        .param("start", "10:00")
                        .param("end", "10:00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", "24-12-2026")
                        .param("start", "10:00")
                        .param("end", "11:00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldIsolateDeactivatedRoomWhilePreservingExistingBookingsOnReactivation() throws Exception {
        Room room = roomRepository.save(new Room("SR-101", "Study Room 101", RoomType.STUDY_ROOM, 6, true));
        reservationRepository.save(new Reservation(
                room.getId(), "student-1",
                TEST_DATE.atTime(10, 0), TEST_DATE.atTime(11, 0),
                ReservationStatus.CONFIRMED
        ));

        room.setActive(false);
        roomRepository.save(room);

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", "2026-12-24")
                        .param("start", "11:00")
                        .param("end", "12:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        List<Reservation> preserved = reservationRepository.findByRoomId(room.getId());
        assertThat(preserved).hasSize(1);
        assertThat(preserved.get(0).getStatus()).isEqualTo(ReservationStatus.CONFIRMED);

        room.setActive(true);
        roomRepository.save(room);

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", "2026-12-24")
                        .param("start", "10:00")
                        .param("end", "11:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/rooms/available")
                        .param("date", "2026-12-24")
                        .param("start", "11:00")
                        .param("end", "12:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].code").value("SR-101"));
    }
}