package com.inpro.users.service.impl;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.BDDMockito.given;
import com.inpro.users.domain.enums.UserType;
import com.inpro.users.domain.exception.SenhaInvalidaException;
import com.inpro.users.domain.exception.UsuarioNaoEncontradoException;
import com.inpro.users.domain.model.User;
import com.inpro.users.repository.UserRepository;
import com.inpro.users.util.PasswordHashUtil;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository repository;

    private PasswordHashUtil passwordHashUtil;
    private AuthServiceImpl service;

    @BeforeEach
    void setUp() {
        passwordHashUtil = new PasswordHashUtil(new BCryptPasswordEncoder());
        service = new AuthServiceImpl(repository, passwordHashUtil);
    }

    @Test
    void shouldAuthenticateWhenLoginAndPasswordAreValid() {
        User user = buildUser("rosedias", "Password@123");

        given(repository.findByLogin("rosedias")).willReturn(Optional.of(user));

        boolean authenticated = service.authenticate("rosedias", "Password@123");

        assertTrue(authenticated);
    }

    @Test
    void shouldThrowUsuarioNaoEncontradoWhenLoginDoesNotExist() {
        given(repository.findByLogin("unknown")).willReturn(Optional.empty());

        UsuarioNaoEncontradoException exception = assertThrows(UsuarioNaoEncontradoException.class,
                () -> service.authenticate("unknown", "Password@123"));

        assertTrue(exception.getMessage().contains("Login not found"));
    }

    @Test
    void shouldThrowSenhaInvalidaWhenPasswordIsIncorrect() {
        User user = buildUser("rosedias", "Password@123");

        given(repository.findByLogin("rosedias")).willReturn(Optional.of(user));

        SenhaInvalidaException exception = assertThrows(SenhaInvalidaException.class,
                () -> service.authenticate("rosedias", "Wrong@123"));

        assertTrue(exception.getMessage().contains("Password is incorrect"));
    }

    private User buildUser(String login, String rawPassword) {
        return User.restore(
                UUID.randomUUID(),
                "Rose Dias",
                "rose@example.com",
                login,
                passwordHashUtil.hash(rawPassword),
                "Rua Central",
                UserType.CUSTOMER,
                LocalDateTime.now(),
                null
        );
    }
}
