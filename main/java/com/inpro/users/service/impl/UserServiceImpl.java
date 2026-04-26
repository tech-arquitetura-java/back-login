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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional
    public UserResponse create(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DomainException("E-mail já registado");
        }
        User saved = userRepository.save(userMapper.toEntity(request));
        return userMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        return userRepository.findById(id)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> listAll() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .toList();
    }
}
