package com.inpro.users.domain.exception;

public class BusinessException extends DomainException {

    public BusinessException(String message) {
        this(message, "about:blank", "Erro de negócio", 400);
    }

    protected BusinessException(String detail, String type, String title, int status) {
        super(detail, type, title, status);
    }
}
