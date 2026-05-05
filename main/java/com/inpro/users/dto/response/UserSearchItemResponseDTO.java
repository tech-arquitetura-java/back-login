package com.inpro.users.dto.response;

import java.util.UUID;

public record UserSearchItemResponseDTO(
        UUID id,
        String name,
        String email
) {
}
