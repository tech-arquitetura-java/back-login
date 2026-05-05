package com.inpro.users.service;

import com.inpro.users.dto.request.UserRequestDTO;
import com.inpro.users.dto.response.UserResponseDTO;
import java.util.UUID;

public interface UserService {

    UserResponseDTO createUser(UserRequestDTO request);

    UserResponseDTO findById(UUID id);
}
