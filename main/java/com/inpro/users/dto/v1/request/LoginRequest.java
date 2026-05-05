package com.inpro.users.dto.v1.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Schema(example = "rosedias")
        @NotBlank String login,
        @Schema(example = "Password@123")
        @NotBlank String password
) { }
