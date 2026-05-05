package com.inpro.users.dto.v1.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resposta de erro padronizada RFC 7807")
public record ProblemDetail(
        @Schema(example = "about:blank")
        String type,
        @Schema(example = "Recurso não encontrado")
        String title,
        @Schema(example = "404")
        int status,
        @Schema(example = "Rota não encontrada")
        String detail
) { }
