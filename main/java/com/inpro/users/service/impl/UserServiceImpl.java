package com.inpro.users.service.impl;

import com.inpro.users.domain.exception.EmailAlreadyExistsException;
import com.inpro.users.domain.model.User;
import com.inpro.users.dto.request.UserRequestDTO;
import com.inpro.users.dto.response.UserResponseDTO;
import com.inpro.users.mapper.UserMapper;
import com.inpro.users.repository.UserRepository;
import com.inpro.users.service.UserService;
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
}
