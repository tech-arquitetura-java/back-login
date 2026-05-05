package com.inpro.users.service;

import com.inpro.users.dto.request.ChangePasswordRequest;
import com.inpro.users.dto.request.UpdateUserRequest;
import com.inpro.users.dto.request.UserRequestDTO;
import com.inpro.users.dto.response.UserResponseDTO;
import java.util.List;
import java.util.UUID;

public interface UserService {

    UserResponseDTO createUser(UserRequestDTO request);

    UserResponseDTO findById(UUID id);

    List<UserResponseDTO> findByName(String name);

    UserResponseDTO updateUser(UUID id, UpdateUserRequest request);

    void changeMyPassword(UUID userId, ChangePasswordRequest request);

    void deleteUser(UUID id);
}
