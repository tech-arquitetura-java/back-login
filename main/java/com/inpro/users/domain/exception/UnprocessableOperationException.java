package com.inpro.users.domain.exception;

public class UnprocessableOperationException extends RuntimeException {

    public UnprocessableOperationException(String message) {
        super(message);
    }
}
