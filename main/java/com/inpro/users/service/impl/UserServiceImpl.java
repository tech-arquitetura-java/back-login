package com.inpro.users.service.impl;

import com.inpro.users.domain.exception.EmailAlreadyExistsException;
import com.inpro.users.domain.exception.ResourceNotFoundException;
import com.inpro.users.domain.exception.UnauthorizedException;
import com.inpro.users.domain.exception.UnprocessableOperationException;
import com.inpro.users.domain.model.User;
import com.inpro.users.dto.request.ChangePasswordRequest;
import com.inpro.users.dto.request.UpdateUserRequest;
import com.inpro.users.dto.request.UserRequestDTO;
import com.inpro.users.dto.response.UserResponseDTO;
import com.inpro.users.mapper.UserMapper;
import com.inpro.users.repository.UserRepository;
import com.inpro.users.service.UserService;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserResponseDTO createUser(UserRequestDTO request) {

        repository.findByEmail(request.getEmail())
                .ifPresent(user -> {
                    throw new EmailAlreadyExistsException();
                });

        String encodedPassword = passwordEncoder.encode(request.getPassword());
        User user = UserMapper.toEntity(request, encodedPassword);

        User saved = repository.save(user);

        return UserMapper.toResponse(saved);
    }

    @Override
    public UserResponseDTO findById(UUID id) {
        return UserMapper.toResponse(findExistingUser(id));
    }

    @Override
    public UserResponseDTO updateUser(UUID id, UpdateUserRequest request) {
        User user = findExistingUser(id);
        user.updateUserData(request.getName(), request.getLogin(), request.getAddress());

        User updatedUser = repository.save(user);
        return UserMapper.toResponse(updatedUser);
    }

    @Override
    public void changeMyPassword(UUID userId, ChangePasswordRequest request) {
        User user = findAuthenticatedUser(userId);

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new UnauthorizedException("Current password is incorrect");
        }

        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new UnprocessableOperationException("New password must be different from current password");
        }

        user.changePassword(passwordEncoder.encode(request.getNewPassword()));
        repository.save(user);
    }

    private User findExistingUser(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private User findAuthenticatedUser(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found"));
    }
}
