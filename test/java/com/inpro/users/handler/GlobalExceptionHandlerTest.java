package com.inpro.users.handler;

import com.inpro.users.domain.exception.ResourceNotFoundException;
import com.inpro.users.domain.exception.UnprocessableOperationException;
import com.inpro.users.domain.exception.ValidationException;
import com.inpro.users.dto.v1.response.ProblemDetail;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void shouldReturnProblemDetailForBadRequest() {
        ResponseEntity<ProblemDetail> response = handler.handleDomainValidation(
                new ValidationException("Invalid email"));

        assertProblemDetail(response, HttpStatus.BAD_REQUEST, "Invalid email");
    }

    @Test
    void shouldReturnProblemDetailForNotFound() {
        ResponseEntity<ProblemDetail> response = handler.handleResourceNotFound(
                new ResourceNotFoundException("User not found"));

        assertProblemDetail(response, HttpStatus.NOT_FOUND, "User not found");
    }

    @Test
    void shouldReturnProblemDetailForUnprocessableEntity() {
        ResponseEntity<ProblemDetail> response = handler.handleUnprocessableOperation(
                new UnprocessableOperationException("New password must be different from current password"));

        assertProblemDetail(response, HttpStatus.UNPROCESSABLE_ENTITY,
                "New password must be different from current password");
    }

    @Test
    void shouldReturnProblemDetailForInternalServerError() {
        ResponseEntity<ProblemDetail> response = handler.handleUnexpected(
                new RuntimeException("Database unavailable"));

        assertProblemDetail(response, HttpStatus.INTERNAL_SERVER_ERROR, "Ocorreu um erro inesperado");
    }

    private void assertProblemDetail(ResponseEntity<ProblemDetail> response, HttpStatus status, String detail) {
        assertThat(response.getStatusCode()).isEqualTo(status);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().type()).isEqualTo("about:blank");
        assertThat(response.getBody().title()).isNotBlank();
        assertThat(response.getBody().status()).isEqualTo(status.value());
        assertThat(response.getBody().detail()).isEqualTo(detail);
    }
}
