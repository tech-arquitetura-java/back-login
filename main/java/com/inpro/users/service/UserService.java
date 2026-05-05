package com.inpro.users.service;

import com.inpro.users.dto.request.ChangePasswordRequest;
import com.inpro.users.dto.request.UpdateUserRequest;
import com.inpro.users.dto.request.UserRequestDTO;
import com.inpro.users.dto.response.UserSearchResponseDTO;
import com.inpro.users.dto.response.UserResponseDTO;
import java.util.UUID;

public interface UserService {

    UserResponseDTO createUser(UserRequestDTO request);

    UserResponseDTO findById(UUID id);

    UserSearchResponseDTO findByName(String name);

    UserResponseDTO updateUser(UUID id, UpdateUserRequest request);

    void changeMyPassword(UUID userId, ChangePasswordRequest request);

    void deleteUser(UUID id);
}
