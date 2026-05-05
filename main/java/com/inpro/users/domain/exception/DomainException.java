package com.inpro.users.domain.exception;

public abstract class DomainException extends RuntimeException {

    private final String type;
    private final String title;
    private final int status;

    protected DomainException(String detail, String type, String title, int status) {
        super(detail);
        this.type = type;
        this.title = title;
        this.status = status;
    }

    public String getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public int getStatus() {
        return status;
    }

    public String getDetail() {
        return getMessage();
    }
}
