package com.inpro.users.service.impl;

import com.inpro.users.domain.exception.DomainException;
import com.inpro.users.domain.exception.ResourceNotFoundException;
import com.inpro.users.domain.model.User;
import com.inpro.users.dto.request.CreateUserRequest;
import com.inpro.users.dto.response.UserResponse;
import com.inpro.users.mapper.UserMapper;
import com.inpro.users.repository.UserRepository;
import com.inpro.users.service.UserService;
import java.util.List;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserResponse create(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DomainException("E-mail já registado");
        }
        if (userRepository.existsByLogin(request.login())) {
            throw new DomainException("Login já em uso");
        }
        String passwordHash = passwordEncoder.encode(request.password());
        User user = new User(
                request.name(),
                request.email(),
                request.login(),
                passwordHash,
                request.address(),
                request.userType()
        );
        var saved = userRepository.save(UserMapper.toEntity(user));
        return UserMapper.toRecord(UserMapper.toDomain(saved));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getById(UUID id) {
        return userRepository.findById(id)
                .map(UserMapper::toDomain)
                .map(UserMapper::toRecord)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> listAll() {
        return userRepository.findAll().stream()
                .map(UserMapper::toDomain)
                .map(UserMapper::toRecord)
                .toList();
    }
}
