package com.linkvault.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.linkvault.dto.CreateUrlRequest;
import com.linkvault.dto.UrlResponse;
import com.linkvault.enums.UrlStatus;
import com.linkvault.service.UrlService;
import java.time.Clock;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({UrlController.class, RedirectController.class})
class UrlControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @TestConfiguration
    static class StubConfig {
        @Bean
        UrlService urlService() {
            return new UrlService(null, null, Clock.systemUTC(), "http://localhost:8080") {
                @Override
                public UrlResponse createShortUrl(CreateUrlRequest request) {
                    LocalDateTime now = LocalDateTime.of(2026, 12, 3, 12, 0);
                    return new UrlResponse(
                            1L,
                            "https://example.com",
                            "abc123",
                            "http://localhost:8080/abc123",
                            true,
                            UrlStatus.ACTIVE,
                            0L,
                            now,
                            now,
                            null,
                            null
                    );
                }

                @Override
                public String resolveAndRecordClick(String shortCode) {
                    return "https://example.com";
                }
            };
        }
    }

    @Test
    void createShortUrl_returns201() throws Exception {
        mockMvc.perform(post("/api/v1/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"originalUrl\":\"https://example.com\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.shortCode").value("abc123"))
                .andExpect(jsonPath("$.originalUrl").value("https://example.com"));
    }

    @Test
    void createShortUrl_blankUrl_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"originalUrl\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    @Test
    void redirect_returns302WithLocation() throws Exception {
        mockMvc.perform(get("/abc123"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "https://example.com"));
    }
}
