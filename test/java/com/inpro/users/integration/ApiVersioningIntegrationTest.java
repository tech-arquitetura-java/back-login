package com.inpro.users.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiVersioningIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldRespondOnV1Endpoints() throws Exception {
        mockMvc.perform(get("/api/v1/users").param("name", "unknown"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnNotFoundForUnversionedRoutes() throws Exception {
        mockMvc.perform(get("/users").param("name", "unknown"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/auth/login"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldAllowV2EndpointsToCoexistWithV1() throws Exception {
        mockMvc.perform(get("/api/v2/version-check"))
                .andExpect(status().isOk())
                .andExpect(content().string("v2-ready"));

        mockMvc.perform(get("/api/v1/users").param("name", "unknown"))
                .andExpect(status().isOk());
    }

    @TestConfiguration
    static class V2TestConfiguration {

        @Bean
        V2VersionCheckController v2VersionCheckController() {
            return new V2VersionCheckController();
        }
    }

    @RestController
    static class V2VersionCheckController {

        @GetMapping("/api/v2/version-check")
        ResponseEntity<String> versionCheck() {
            return ResponseEntity.ok("v2-ready");
        }
    }
}
