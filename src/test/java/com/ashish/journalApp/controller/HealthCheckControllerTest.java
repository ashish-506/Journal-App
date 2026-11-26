package com.ashish.journalApp.controller;

import com.ashish.journalApp.exception.GlobalExceptionHandler;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.ashish.journalApp.config.SecurityConfig;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HealthCheckController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class HealthCheckControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MongoTemplate mongoTemplate;

    @Test
    void healthCheck_WhenMongoConnected_Returns200Up() throws Exception {
        when(mongoTemplate.executeCommand("{ ping: 1 }"))
                .thenReturn(new Document("ok", 1.0));

        mockMvc.perform(get("/public/health-check"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.database").value("CONNECTED"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void healthCheck_WhenMongoUnreachable_Returns503Down() throws Exception {
        when(mongoTemplate.executeCommand("{ ping: 1 }"))
                .thenThrow(new RuntimeException("Connection timed out"));

        mockMvc.perform(get("/public/health-check"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value("DOWN"))
                .andExpect(jsonPath("$.database").value("DISCONNECTED"));
    }

    @Test
    void unknownEndpoint_ReturnsUniform404ErrorResponse() throws Exception {
        mockMvc.perform(get("/public/non-existent-route"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.path").value("/public/non-existent-route"));
    }

    @Test
    void wrongHttpMethod_ReturnsUniform405ErrorResponse() throws Exception {
        mockMvc.perform(post("/public/health-check"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.error").value("METHOD_NOT_ALLOWED"));
    }
}