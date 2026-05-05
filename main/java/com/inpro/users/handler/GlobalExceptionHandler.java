package com.inpro.users.handler;

import com.inpro.users.domain.exception.BusinessException;
import com.inpro.users.domain.exception.DomainException;
import com.inpro.users.domain.exception.EmailAlreadyExistsException;
import com.inpro.users.domain.exception.ResourceNotFoundException;
import com.inpro.users.domain.exception.SenhaInvalidaException;
import com.inpro.users.domain.exception.UnauthorizedException;
import com.inpro.users.domain.exception.UnprocessableOperationException;
import com.inpro.users.domain.exception.UsuarioNaoEncontradoException;
import com.inpro.users.dto.response.ErrorResponse;
import java.time.OffsetDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String INVALID_CREDENTIALS_MESSAGE = "Credenciais inválidas";

    @ExceptionHandler({UsuarioNaoEncontradoException.class, SenhaInvalidaException.class})
    public ResponseEntity<ErrorResponse> handleInvalidCredentials(RuntimeException ex) {
        LOGGER.warn("Authentication failed: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse(INVALID_CREDENTIALS_MESSAGE, OffsetDateTime.now()));
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ProblemDetail handleEmailAlreadyExists(EmailAlreadyExistsException ex) {
        return buildProblem(HttpStatus.CONFLICT, "E-mail já registado", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .findFirst()
                .orElse("Dados inválidos");
        return buildProblem(HttpStatus.BAD_REQUEST, "Erro de validação", detail);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleMalformedJson(HttpMessageNotReadableException ex) {
        String detail = ex.getMostSpecificCause().getMessage() != null
                ? ex.getMostSpecificCause().getMessage()
                : ex.getMessage();
        return buildProblem(HttpStatus.BAD_REQUEST, "Corpo JSON inválido ou tipo incompreensível", detail);
    }

    @ExceptionHandler(DomainException.class)
    public ProblemDetail handleDomain(DomainException ex) {
        return buildProblem(HttpStatus.BAD_REQUEST, "Dados inválidos", ex.getMessage());
    }

    @ExceptionHandler(BusinessException.class)
    public ProblemDetail handleBusiness(BusinessException ex) {
        return buildProblem(HttpStatus.BAD_REQUEST, "Erro de negócio", ex.getMessage());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleResourceNotFound(ResourceNotFoundException ex) {
        return buildProblem(HttpStatus.NOT_FOUND, "Recurso não encontrado", ex.getMessage());
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ProblemDetail handleUnauthorized(UnauthorizedException ex) {
        return buildProblem(HttpStatus.UNAUTHORIZED, "Não autorizado", ex.getMessage());
    }

    @ExceptionHandler(UnprocessableOperationException.class)
    public ProblemDetail handleUnprocessableOperation(UnprocessableOperationException ex) {
        return buildProblem(HttpStatus.UNPROCESSABLE_ENTITY, "Operação inválida", ex.getMessage());
    }

    private ProblemDetail buildProblem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatus(status);
        problem.setTitle(title);
        problem.setDetail(detail);
        return problem;
    }
}
