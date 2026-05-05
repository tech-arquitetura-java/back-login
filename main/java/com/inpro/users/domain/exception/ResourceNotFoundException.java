package com.inpro.users.domain.exception;

public class ResourceNotFoundException extends DomainException {

    public ResourceNotFoundException(String message) {
        super(message, "about:blank", "Recurso não encontrado", 404);
    }
}
