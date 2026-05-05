package com.inpro.users.dto.v1.response;

import java.util.UUID;

public record UserSearchItemResponseDTO(
        UUID id,
        String name,
        String email
) {
}
