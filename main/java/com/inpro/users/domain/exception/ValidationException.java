package com.inpro.users.domain.exception;

public class ValidationException extends DomainException {

    public ValidationException(String message) {
        super(message, "about:blank", "Erro de validação", 400);
    }
}
