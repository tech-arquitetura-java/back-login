package com.inpro.users.service.v1;

import com.inpro.users.dto.v1.request.ChangePasswordRequest;
import com.inpro.users.dto.v1.request.UpdateUserRequest;
import com.inpro.users.dto.v1.request.UserRequestDTO;
import com.inpro.users.dto.v1.response.UserSearchResponseDTO;
import com.inpro.users.dto.v1.response.UserResponseDTO;
import java.util.UUID;

public interface UserService {

    UserResponseDTO createUser(UserRequestDTO request);

    UserResponseDTO findById(UUID id);

    UserSearchResponseDTO findByName(String name);

    UserResponseDTO updateUser(UUID id, UpdateUserRequest request);

    void changeMyPassword(UUID userId, ChangePasswordRequest request);

    void deleteUser(UUID id);
}
