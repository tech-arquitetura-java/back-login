package com.inpro.users.service;

import com.inpro.users.dto.request.CreateUserRequest;
import com.inpro.users.dto.response.UserResponse;
import java.util.List;

public interface UserService {

    UserResponse create(CreateUserRequest request);

    UserResponse getById(Long id);

    List<UserResponse> listAll();
}
