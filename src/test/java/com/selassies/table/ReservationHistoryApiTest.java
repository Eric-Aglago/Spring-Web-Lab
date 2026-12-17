package com.selassies.table;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ReservationHistoryApiTest {

    private static final String BOOKING = """
            {"tableId":3,"date":"2026-12-24","time":"19:30","partySize":3,
             "guestName":"Yaa Boateng","phone":"0209988776"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void recordsACreatedReservation() throws Exception {
        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON).content(BOOKING));

        mockMvc.perform(get("/api/reservations/3/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].type").value("CREATED"))
                .andExpect(jsonPath("$[0].after.tableId").value(3));
    }

    @Test
    void keepsTheDetailsFromBeforeAChange() throws Exception {
        mockMvc.perform(put("/api/reservations/1")
                .contentType(MediaType.APPLICATION_JSON).content(BOOKING));

        mockMvc.perform(get("/api/reservations/1/history"))
                .andExpect(jsonPath("$[0].type").value("CHANGED"))
                .andExpect(jsonPath("$[0].before.partySize").value(4))
                .andExpect(jsonPath("$[0].after.partySize").value(3));
    }

    @Test
    void keepsACancelledReservation() throws Exception {
        mockMvc.perform(delete("/api/reservations/1"));

        mockMvc.perform(get("/api/reservations/1/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("CANCELLED"))
                .andExpect(jsonPath("$[0].before.date").value("2026-12-12"));
    }

    @Test
    void leavesOutGuestNameAndPhone() throws Exception {
        mockMvc.perform(delete("/api/reservations/1"));

        mockMvc.perform(get("/api/reservations/1/history"))
                .andExpect(content().string(not(containsString("Ama Owusu"))))
                .andExpect(content().string(not(containsString("0244000111"))));
    }

    @Test
    void returnsAnEmptyHistoryWhenNothingHasChanged() throws Exception {
        mockMvc.perform(get("/api/reservations/1/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void returnsNotFoundForAnUnknownReservation() throws Exception {
        mockMvc.perform(get("/api/reservations/99/history"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Reservation 99 not found"));
    }

    @Test
    void refusesAReservationIdThatIsNotANumber() throws Exception {
        mockMvc.perform(get("/api/reservations/abc/history"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.reservationId").value("has the wrong format"));
    }
}
