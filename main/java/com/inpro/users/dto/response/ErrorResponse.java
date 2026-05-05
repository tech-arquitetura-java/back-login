package com.inpro.users.dto.response;

import java.time.OffsetDateTime;

public record ErrorResponse(
        String erro,
        OffsetDateTime timestamp
) { }
