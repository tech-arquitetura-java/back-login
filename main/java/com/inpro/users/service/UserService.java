package com.inpro.users.service;

import com.inpro.users.dto.request.CreateUserRequest;
import com.inpro.users.dto.response.UserResponse;
import java.util.List;
import java.util.UUID;

public interface UserService {

    UserResponse create(CreateUserRequest request);

    UserResponse getById(UUID id);

    List<UserResponse> listAll();
}
