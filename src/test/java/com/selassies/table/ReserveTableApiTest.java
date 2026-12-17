package com.selassies.table;

import static org.hamcrest.Matchers.endsWith;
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

import java.util.UUID;

@SpringBootTest
@AutoConfigureMockMvc
@Import(FixedClockConfig.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ReserveTableApiTest {

    private static final String TABLE_3 = "/api/tables/3/reservations";
    private static final String BOOKING = """
            {"date":"2026-12-24","time":"19:30","partySize":3,
             "guestName":"Yaa Boateng","phone":"0209988776"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void reservesAFreeTable() throws Exception {
        reserve(TABLE_3, BOOKING)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/reservations/3")))
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.tableId").value(3))
                .andExpect(jsonPath("$.time").value("19:30:00"));
    }

    @Test
    void showsTheNewReservationOnTheExistingEndpoint() throws Exception {
        reserve(TABLE_3, BOOKING);

        mockMvc.perform(get("/api/reservations/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.guestName").value("Yaa Boateng"));
    }

    @Test
    void recordsTheReservationInItsHistory() throws Exception {
        reserve(TABLE_3, BOOKING);

        mockMvc.perform(get("/api/reservations/3/history"))
                .andExpect(jsonPath("$[0].type").value("CREATED"))
                .andExpect(jsonPath("$[0].occurredAt").value("2026-12-01T10:00:00Z"));
    }

    @Test
    void refusesATableThatIsTaken() throws Exception {
        reserve(TABLE_3, BOOKING);

        reserve(TABLE_3, BOOKING.replace("19:30", "20:00"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("Table 3 is already taken for that date and time"));
    }

    @Test
    void refusesATableBookedThroughTheOlderEndpoint() throws Exception {
        reserve("/api/tables/2/reservations", BOOKING.replace("12-24", "12-12"))
                .andExpect(status().isConflict());
    }

    @Test
    void refusesAnUnknownTable() throws Exception {
        reserve("/api/tables/99/reservations", BOOKING)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Table 99 not found"));
    }

    @Test
    void refusesAPartyBiggerThanTheTable() throws Exception {
        reserve(TABLE_3, BOOKING.replace("\"partySize\":3", "\"partySize\":5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.partySize").value("must not be more than 4"));
    }

    @Test
    void refusesADateInThePast() throws Exception {
        reserve(TABLE_3, BOOKING.replace("2026-12-24", "2026-11-30"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.date").value("must not be in the past"));
    }

    @Test
    void refusesATimeOutsideOpeningHours() throws Exception {
        reserve(TABLE_3, BOOKING.replace("19:30", "03:00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.time")
                        .value("must be one of the bookable start times"));
    }

    @Test
    void namesEveryMissingField() throws Exception {
        reserve(TABLE_3, "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.date").exists())
                .andExpect(jsonPath("$.fields.time").exists())
                .andExpect(jsonPath("$.fields.partySize").exists())
                .andExpect(jsonPath("$.fields.guestName").exists())
                .andExpect(jsonPath("$.fields.phone").exists());
    }

    @Test
    void namesAFieldWithTheWrongFormat() throws Exception {
        reserve(TABLE_3, BOOKING.replace("2026-12-24", "Christmas"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.date").value("has the wrong format"));
    }

    @Test
    void refusesBrokenJson() throws Exception {
        reserve(TABLE_3, "{broken")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request body could not be read"));
    }

    @Test
    void refusesAMissingBody() throws Exception {
        reserve(TABLE_3, "")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request body could not be read"));
    }

    @Test
    void refusesATableIdThatIsNotANumber() throws Exception {
        reserve("/api/tables/window/reservations", BOOKING)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.tableId").value("has the wrong format"));
    }

    private ResultActions reserve(String uri, String body) throws Exception {
        return mockMvc.perform(post(uri)
                .header("Idempotency-Key", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
