package com.inpro.users.service.impl;

import com.inpro.users.domain.exception.SenhaInvalidaException;
import com.inpro.users.domain.exception.UsuarioNaoEncontradoException;
import com.inpro.users.domain.model.User;
import com.inpro.users.repository.UserRepository;
import com.inpro.users.service.v1.AuthService;
import com.inpro.users.util.PasswordHashUtil;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository repository;
    private final PasswordHashUtil passwordHashUtil;

    public AuthServiceImpl(UserRepository repository, PasswordHashUtil passwordHashUtil) {
        this.repository = repository;
        this.passwordHashUtil = passwordHashUtil;
    }

    @Override
    public boolean authenticate(String login, String password) {
        User user = repository.findByLogin(login)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Login not found"));

        if (!passwordHashUtil.matches(password, user.getPassword())) {
            throw new SenhaInvalidaException("Password is incorrect");
        }

        return true;
    }
}
