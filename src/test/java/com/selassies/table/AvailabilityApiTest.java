package com.selassies.table;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

/** The clock is fixed at 10:00 on 1 December 2026. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(FixedClockConfig.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AvailabilityApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listsOnlyTablesBigEnoughForTheParty() throws Exception {
        findFreeSlots("2026-12-24", "5")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].label").value("T4"));
    }

    @Test
    void offersEveryStartTimeOnAnEmptyDay() throws Exception {
        findFreeSlots("2026-12-24", "5")
                .andExpect(jsonPath("$[0].freeTimes.length()").value(17))
                .andExpect(jsonPath("$[0].freeTimes[0]").value("12:00:00"))
                .andExpect(jsonPath("$[0].freeTimes[16]").value("20:00:00"));
    }

    @Test
    void leavesOutTimesThatOverlapABooking() throws Exception {
        findFreeSlots("2026-12-12", "4")
                .andExpect(jsonPath("$[0].label").value("T2"))
                .andExpect(jsonPath("$[0].freeTimes.length()").value(11))
                .andExpect(jsonPath("$[0].freeTimes", hasItem("17:00:00")))
                .andExpect(jsonPath("$[0].freeTimes", not(hasItem("17:30:00"))));
    }

    @Test
    void stopsOfferingASlotOnceItIsReserved() throws Exception {
        mockMvc.perform(post("/api/tables/4/reservations")
                .header("Idempotency-Key", "booking-attempt-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"date":"2026-12-24","time":"14:00","partySize":6,
                         "guestName":"Yaa Boateng","phone":"0209988776"}
                        """));

        findFreeSlots("2026-12-24", "6")
                .andExpect(jsonPath("$[0].freeTimes", hasItem("12:00:00")))
                .andExpect(jsonPath("$[0].freeTimes", not(hasItem("14:00:00"))));
    }

    @Test
    void offersNothingForAPastDate() throws Exception {
        findFreeSlots("2026-11-30", "2")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void namesEveryMissingParameter() throws Exception {
        mockMvc.perform(get("/api/availability"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.date").exists())
                .andExpect(jsonPath("$.fields.partySize").exists());
    }

    @Test
    void refusesAPartyOfZero() throws Exception {
        findFreeSlots("2026-12-24", "0")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.partySize").exists());
    }

    @Test
    void namesAParameterWithTheWrongFormat() throws Exception {
        findFreeSlots("Christmas", "2")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.date").value("has the wrong format"));
    }

    private ResultActions findFreeSlots(String date, String partySize) throws Exception {
        return mockMvc.perform(get("/api/availability")
                .param("date", date).param("partySize", partySize));
    }
}
