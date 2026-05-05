package com.inpro.users.service.impl;

import com.inpro.users.domain.exception.SenhaInvalidaException;
import com.inpro.users.domain.exception.UsuarioNaoEncontradoException;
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
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Login not found"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new SenhaInvalidaException("Password is incorrect");
        }

        return true;
    }
}
