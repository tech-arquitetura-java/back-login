package com.inpro.users.dto.v1.response;

import java.util.List;

public record UserSearchResponseDTO(
        List<UserSearchItemResponseDTO> data,
        int total
) {
}
