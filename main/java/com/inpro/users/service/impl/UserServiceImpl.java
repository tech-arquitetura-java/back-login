package com.inpro.users.service.impl;

import com.inpro.users.domain.exception.DomainException;
import com.inpro.users.domain.model.User;
import com.inpro.users.dto.request.UserRequestDTO;
import com.inpro.users.dto.response.UserResponseDTO;
import com.inpro.users.mapper.UserMapper;
import com.inpro.users.repository.UserRepository;
import com.inpro.users.service.UserService;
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
    public UserResponseDTO createUser(UserRequestDTO request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DomainException("E-mail já registado");
        }
        if (userRepository.existsByLogin(request.getLogin())) {
            throw new DomainException("Login já em uso");
        }
        String passwordHash = passwordEncoder.encode(request.getPassword());
        User user = new User(
                request.getName(),
                request.getEmail(),
                request.getLogin(),
                passwordHash,
                request.getAddress(),
                request.getUserType()
        );
        User saved = userRepository.save(user);
        return UserMapper.toResponse(saved);
    }
}
