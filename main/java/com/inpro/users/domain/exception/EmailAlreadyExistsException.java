package com.inpro.users.domain.exception;

public class EmailAlreadyExistsException extends BusinessException {

    public EmailAlreadyExistsException() {
        super("Email already in use", "about:blank", "E-mail já registado", 409);
    }
}
