package com.inpro.users.service.impl;

import com.inpro.users.domain.exception.ResourceNotFoundException;
import com.inpro.users.domain.exception.UnauthorizedException;
import com.inpro.users.domain.model.User;
import com.inpro.users.repository.UserRepository;
import com.inpro.users.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public boolean authenticate(String login, String password) {
        User user = repository.findByLogin(login)
                .orElseThrow(() -> new ResourceNotFoundException("Login not found"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new UnauthorizedException("Password is incorrect");
        }

        return true;
    }
}
