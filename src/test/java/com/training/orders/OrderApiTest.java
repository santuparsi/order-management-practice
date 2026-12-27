package com.training.orders;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OrderApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test
    void orderLifecycle() throws Exception {
        String result = mvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"customerName":"Ravi","productName":"Keyboard","quantity":2,"unitPrice":750.00}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andExpect(jsonPath("$.totalAmount").value(1500.0))
                .andReturn().getResponse().getContentAsString();

        long id = json.readTree(result).get("id").asLong();
        mvc.perform(get("/api/orders/" + id)).andExpect(status().isOk());
        mvc.perform(get("/api/orders")).andExpect(status().isOk());
        mvc.perform(patch("/api/orders/" + id + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"CONFIRMED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
        mvc.perform(delete("/api/orders/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/orders/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidOrder() throws Exception {
        mvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"customerName\":\"\",\"productName\":\"Mouse\",\"quantity\":0,\"unitPrice\":10}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void healthEndpoint() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
