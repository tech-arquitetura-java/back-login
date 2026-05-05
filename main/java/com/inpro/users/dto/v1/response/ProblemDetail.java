package com.inpro.users.dto.v1.response;

public record ProblemDetail(
        String type,
        String title,
        int status,
        String detail
) { }
