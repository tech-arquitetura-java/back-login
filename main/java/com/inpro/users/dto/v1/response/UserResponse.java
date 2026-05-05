package com.inpro.users.dto.v1.response;

import com.inpro.users.domain.enums.UserType;
import java.time.LocalDateTime;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String name,
        String email,
        String login,
        String address,
        UserType userType,
        LocalDateTime lastModifiedAt
) { }
