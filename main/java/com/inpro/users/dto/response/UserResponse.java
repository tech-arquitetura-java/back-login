package com.inpro.users.dto.response;

import com.inpro.users.domain.enums.UserStatus;

public record UserResponse(
        Long id,
        String email,
        String name,
        UserStatus status
) { }
