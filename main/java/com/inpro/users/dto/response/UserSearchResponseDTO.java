package com.inpro.users.dto.response;

import java.util.List;

public record UserSearchResponseDTO(
        List<UserSearchItemResponseDTO> data,
        int total
) {
}
