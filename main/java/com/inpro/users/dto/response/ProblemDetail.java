package com.inpro.users.dto.response;

public record ProblemDetail(
        String type,
        String title,
        int status,
        String detail
) { }
