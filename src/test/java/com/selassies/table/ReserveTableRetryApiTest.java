package com.selassies.table;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@Import(FixedClockConfig.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ReserveTableRetryApiTest {

    private static final String KEY = "booking-attempt-1";
    private static final String BOOKING = """
            {"date":"2026-12-24","time":"19:30","partySize":3,
             "guestName":"Yaa Boateng","phone":"0209988776"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void aRepeatedRequestDoesNotCreateADuplicate() throws Exception {
        reserve(KEY, BOOKING);
        reserve(KEY, BOOKING);

        expectReservationsOnChristmasEve(1);
    }

    @Test
    void aRepeatedRequestGetsTheOriginalAnswer() throws Exception {
        String firstBody = reserve(KEY, BOOKING).andReturn().getResponse().getContentAsString();

        String secondBody = reserve(KEY, BOOKING)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/reservations/3")))
                .andReturn().getResponse().getContentAsString();

        assertThat(secondBody).isEqualTo(firstBody);
    }

    @Test
    void aRepeatedRequestAddsNothingToTheHistory() throws Exception {
        reserve(KEY, BOOKING);
        reserve(KEY, BOOKING);

        mockMvc.perform(get("/api/reservations/3/history"))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void refusesAKeyUsedForADifferentBooking() throws Exception {
        reserve(KEY, BOOKING);

        reserve(KEY, BOOKING.replace("2026-12-24", "2026-12-25"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.fields.Idempotency-Key").exists());
    }

    @Test
    void aRetryAfterCancellationDoesNotBookAgain() throws Exception {
        reserve(KEY, BOOKING);
        mockMvc.perform(delete("/api/reservations/3"));

        reserve(KEY, BOOKING).andExpect(status().isCreated());

        expectReservationsOnChristmasEve(0);
    }

    @Test
    void aRefusedRequestCanSucceedLaterWithTheSameKey() throws Exception {
        reserve("another-diner", BOOKING);
        reserve(KEY, BOOKING).andExpect(status().isConflict());
        mockMvc.perform(delete("/api/reservations/3"));

        reserve(KEY, BOOKING).andExpect(status().isCreated());
    }

    @Test
    void refusesARequestWithoutAKey() throws Exception {
        mockMvc.perform(post("/api/tables/3/reservations")
                        .contentType(MediaType.APPLICATION_JSON).content(BOOKING))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.Idempotency-Key").value("is required"));
    }

    @Test
    void refusesABlankKey() throws Exception {
        reserve(" ", BOOKING)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.Idempotency-Key").value("is required"));
    }

    @Test
    void refusesAKeyThatIsTooLong() throws Exception {
        reserve("k".repeat(101), BOOKING)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.Idempotency-Key")
                        .value("must be at most 100 characters"));
    }

    private ResultActions reserve(String key, String body) throws Exception {
        return mockMvc.perform(post("/api/tables/3/reservations")
                .header("Idempotency-Key", key)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private void expectReservationsOnChristmasEve(int expected) throws Exception {
        mockMvc.perform(get("/api/reservations").param("date", "2026-12-24"))
                .andExpect(jsonPath("$.length()").value(expected));
    }
}
