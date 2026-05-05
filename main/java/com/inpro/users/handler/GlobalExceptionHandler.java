package com.inpro.users.handler;

import com.inpro.users.domain.exception.BusinessException;
import com.inpro.users.domain.exception.DomainException;
import com.inpro.users.domain.exception.EmailAlreadyExistsException;
import com.inpro.users.domain.exception.ResourceNotFoundException;
import com.inpro.users.domain.exception.SenhaInvalidaException;
import com.inpro.users.domain.exception.UnauthorizedException;
import com.inpro.users.domain.exception.UnprocessableOperationException;
import com.inpro.users.domain.exception.UsuarioNaoEncontradoException;
import com.inpro.users.domain.exception.ValidationException;
import com.inpro.users.dto.v1.response.ProblemDetail;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
@ResponseBody
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String INVALID_CREDENTIALS_MESSAGE = "Credenciais inválidas";

    @ExceptionHandler({UsuarioNaoEncontradoException.class, SenhaInvalidaException.class})
    public ResponseEntity<ProblemDetail> handleInvalidCredentials(RuntimeException ex) {
        LOGGER.warn("Authentication failed: {}", ex.getMessage());
        return buildProblem(HttpStatus.UNAUTHORIZED, "Não autorizado", INVALID_CREDENTIALS_MESSAGE);
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ProblemDetail> handleEmailAlreadyExists(EmailAlreadyExistsException ex) {
        return buildProblem(ex);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(MethodArgumentNotValidException ex) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .findFirst()
                .orElse("Dados inválidos");
        return buildProblem(HttpStatus.BAD_REQUEST, "Erro de validação", detail);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleMalformedJson(HttpMessageNotReadableException ex) {
        String detail = ex.getMostSpecificCause().getMessage() != null
                ? ex.getMostSpecificCause().getMessage()
                : ex.getMessage();
        return buildProblem(HttpStatus.BAD_REQUEST, "Corpo JSON inválido ou tipo incompreensível", detail);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ProblemDetail> handleDomainValidation(ValidationException ex) {
        return buildProblem(ex);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ProblemDetail> handleBusiness(BusinessException ex) {
        return buildProblem(ex);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleResourceNotFound(ResourceNotFoundException ex) {
        return buildProblem(ex);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ProblemDetail> handleNoResourceFound(NoResourceFoundException ex) {
        return buildProblem(HttpStatus.NOT_FOUND, "Recurso não encontrado", "Rota não encontrada");
    }

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ProblemDetail> handleDomain(DomainException ex) {
        return buildProblem(ex);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ProblemDetail> handleUnauthorized(UnauthorizedException ex) {
        return buildProblem(HttpStatus.UNAUTHORIZED, "Não autorizado", ex.getMessage());
    }

    @ExceptionHandler(UnprocessableOperationException.class)
    public ResponseEntity<ProblemDetail> handleUnprocessableOperation(UnprocessableOperationException ex) {
        return buildProblem(HttpStatus.UNPROCESSABLE_ENTITY, "Operação inválida", ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpected(Exception ex) {
        LOGGER.error("Unexpected error", ex);
        return buildProblem(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno", "Ocorreu um erro inesperado");
    }

    private ResponseEntity<ProblemDetail> buildProblem(HttpStatus status, String title, String detail) {
        return ResponseEntity
                .status(status)
                .body(new ProblemDetail("about:blank", title, status.value(), detail));
    }

    private ResponseEntity<ProblemDetail> buildProblem(DomainException ex) {
        return ResponseEntity
                .status(ex.getStatus())
                .body(new ProblemDetail(ex.getType(), ex.getTitle(), ex.getStatus(), ex.getDetail()));
    }
}
