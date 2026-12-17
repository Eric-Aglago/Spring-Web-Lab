package com.selassies.table;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/** The older endpoints must keep Spring's own 400 response, not the ApiError body. */
@SpringBootTest
@AutoConfigureMockMvc
class OlderEndpointsUnreadableInputTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void brokenJsonKeepsItsOriginalResponse() throws Exception {
        var response = mockMvc.perform(MockMvcRequestBuilders.post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON).content("{broken"))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(400);
        assertThat(response.getContentAsString()).isEmpty();
    }

    @Test
    void aNonNumericIdKeepsItsOriginalResponse() throws Exception {
        var response = mockMvc.perform(MockMvcRequestBuilders.get("/api/tables/abc"))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(400);
        assertThat(response.getContentAsString()).isEmpty();
    }
}
