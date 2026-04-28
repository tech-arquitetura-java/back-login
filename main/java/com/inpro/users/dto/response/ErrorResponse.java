package com.inpro.users.dto.response;

public record ErrorResponse(
        String message,
        String code
) { }
