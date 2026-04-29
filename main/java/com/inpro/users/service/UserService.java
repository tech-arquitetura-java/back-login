package com.inpro.users.service;

import com.inpro.users.dto.request.UserRequestDTO;
import com.inpro.users.dto.response.UserResponseDTO;

public interface UserService {

    UserResponseDTO createUser(UserRequestDTO request);
}
