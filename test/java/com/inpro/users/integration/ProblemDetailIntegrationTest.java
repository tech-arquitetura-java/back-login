package com.inpro.users.integration;

import com.inpro.users.domain.exception.ResourceNotFoundException;
import com.inpro.users.domain.exception.UnprocessableOperationException;
import com.inpro.users.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProblemDetailIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnProblemDetailForBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/test/problem-detail/bad-request"))
                .andExpect(status().isBadRequest())
                .andExpect(problemDetailWithStatus(400));
    }

    @Test
    void shouldReturnProblemDetailForNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/test/problem-detail/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(problemDetailWithStatus(404));
    }

    @Test
    void shouldReturnProblemDetailForUnprocessableEntity() throws Exception {
        mockMvc.perform(get("/api/v1/test/problem-detail/unprocessable-entity"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(problemDetailWithStatus(422));
    }

    @Test
    void shouldReturnProblemDetailForInternalServerError() throws Exception {
        mockMvc.perform(get("/api/v1/test/problem-detail/internal-server-error"))
                .andExpect(status().isInternalServerError())
                .andExpect(problemDetailWithStatus(500));
    }

    private static ResultMatcher problemDetailWithStatus(int status) {
        return result -> {
            jsonPath("$.type").value("about:blank").match(result);
            jsonPath("$.title").value(not(emptyString())).match(result);
            jsonPath("$.status").value(status).match(result);
            jsonPath("$.detail").value(not(emptyString())).match(result);
        };
    }

    @TestConfiguration
    static class ProblemDetailTestConfiguration {

        @Bean
        ProblemDetailTestController problemDetailTestController() {
            return new ProblemDetailTestController();
        }
    }

    @RestController
    static class ProblemDetailTestController {

        @GetMapping("/api/v1/test/problem-detail/bad-request")
        void badRequest() {
            throw new ValidationException("Invalid request");
        }

        @GetMapping("/api/v1/test/problem-detail/not-found")
        void notFound() {
            throw new ResourceNotFoundException("User not found");
        }

        @GetMapping("/api/v1/test/problem-detail/unprocessable-entity")
        void unprocessableEntity() {
            throw new UnprocessableOperationException("Operation cannot be processed");
        }

        @GetMapping("/api/v1/test/problem-detail/internal-server-error")
        void internalServerError() {
            throw new RuntimeException("Unexpected failure");
        }
    }
}
