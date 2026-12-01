package com.umc.study;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "app.frontend-origins=http://localhost:5173,https://frontend.example.com")
@AutoConfigureMockMvc
class CorsIntegrationTest {
    @Autowired MockMvc mvc;

    @Test
    void allowedFrontendPreflightDoesNotRequireToken() throws Exception {
        mvc.perform(options("/ratings").header("Origin", "https://frontend.example.com")
            .header("Access-Control-Request-Method", "POST")
            .header("Access-Control-Request-Headers", "authorization,content-type"))
            .andExpect(status().isOk())
            .andExpect(header().string("Access-Control-Allow-Origin", "https://frontend.example.com"));
    }

    @Test
    void unknownFrontendIsRejected() throws Exception {
        mvc.perform(options("/ratings").header("Origin", "https://unknown.example.com")
            .header("Access-Control-Request-Method", "POST"))
            .andExpect(status().isForbidden())
            .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    void actualProtectedRequestStillRequiresTokenAndIncludesCorsHeader() throws Exception {
        mvc.perform(get("/members/me").header("Origin", "http://localhost:5173"))
            .andExpect(status().isUnauthorized())
            .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
            .andExpect(jsonPath("$.code").value("AUTH401_2"));
    }
}
