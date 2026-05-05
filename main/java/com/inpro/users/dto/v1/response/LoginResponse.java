package com.inpro.users.dto.v1.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resposta de autenticação")
public record LoginResponse(
        @Schema(example = "Login successful")
        String message
) {
}
