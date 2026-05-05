package com.inpro.users.service.impl;

import com.inpro.users.domain.exception.EmailAlreadyExistsException;
import com.inpro.users.domain.exception.ResourceNotFoundException;
import com.inpro.users.domain.exception.UnauthorizedException;
import com.inpro.users.domain.exception.UnprocessableOperationException;
import com.inpro.users.domain.model.User;
import com.inpro.users.dto.v1.request.ChangePasswordRequest;
import com.inpro.users.dto.v1.request.UpdateUserRequest;
import com.inpro.users.dto.v1.request.UserRequestDTO;
import com.inpro.users.dto.v1.response.UserSearchItemResponseDTO;
import com.inpro.users.dto.v1.response.UserSearchResponseDTO;
import com.inpro.users.dto.v1.response.UserResponseDTO;
import com.inpro.users.mapper.UserMapper;
import com.inpro.users.repository.UserRepository;
import com.inpro.users.service.v1.UserService;
import com.inpro.users.util.PasswordHashUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository repository;
    private final PasswordHashUtil passwordHashUtil;

    public UserServiceImpl(UserRepository repository, PasswordHashUtil passwordHashUtil) {
        this.repository = repository;
        this.passwordHashUtil = passwordHashUtil;
    }

    @Override
    public UserResponseDTO createUser(UserRequestDTO request) {

        repository.findByEmail(request.getEmail())
                .ifPresent(user -> {
                    throw new EmailAlreadyExistsException();
                });

        String encodedPassword = passwordHashUtil.hash(request.getPassword());
        User user = UserMapper.toEntity(request, encodedPassword);

        User saved = repository.save(user);

        return UserMapper.toResponse(saved);
    }

    @Override
    public UserResponseDTO findById(UUID id) {
        return UserMapper.toResponse(findExistingUser(id));
    }

    @Override
    public UserSearchResponseDTO findByName(String name) {
        List<UserSearchItemResponseDTO> users = repository.findByNameContaining(name).stream()
                .map(UserMapper::toSearchItemResponse)
                .toList();

        return new UserSearchResponseDTO(users, users.size());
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

        if (!passwordHashUtil.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new UnauthorizedException("Current password is incorrect");
        }

        validateNewPassword(request.getNewPassword(), user.getPassword());

        user.changePassword(passwordHashUtil.hash(request.getNewPassword()));
        repository.save(user);
    }

    @Override
    public void deleteUser(UUID id) {
        findExistingUser(id);
        repository.deleteById(id);
    }

    private void validateNewPassword(String newPassword, String currentPasswordHash) {
        List<String> violations = new ArrayList<>();

        if (passwordHashUtil.matches(newPassword, currentPasswordHash)) {
            violations.add("New password must be different from current password");
        }

        if (newPassword.length() < 8) {
            violations.add("New password must be at least 8 characters long");
        }

        if (newPassword.chars().noneMatch(Character::isUpperCase)) {
            violations.add("New password must contain at least one uppercase letter");
        }

        if (newPassword.chars().noneMatch(Character::isLowerCase)) {
            violations.add("New password must contain at least one lowercase letter");
        }

        if (newPassword.chars().noneMatch(Character::isDigit)) {
            violations.add("New password must contain at least one number");
        }

        if (newPassword.chars().noneMatch(ch -> !Character.isLetterOrDigit(ch) && !Character.isWhitespace(ch))) {
            violations.add("New password must contain at least one special character");
        }

        if (newPassword.chars().anyMatch(Character::isWhitespace)) {
            violations.add("New password must not contain whitespace");
        }

        if (!violations.isEmpty()) {
            throw new UnprocessableOperationException(String.join("; ", violations));
        }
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
