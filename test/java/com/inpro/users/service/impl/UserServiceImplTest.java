package com.inpro.users.service.impl;

import com.inpro.users.domain.enums.UserType;
import com.inpro.users.domain.exception.ResourceNotFoundException;
import com.inpro.users.domain.exception.UnauthorizedException;
import com.inpro.users.domain.exception.UnprocessableOperationException;
import com.inpro.users.domain.model.User;
import com.inpro.users.dto.v1.request.ChangePasswordRequest;
import com.inpro.users.dto.v1.response.UserSearchResponseDTO;
import com.inpro.users.repository.UserRepository;
import com.inpro.users.util.PasswordHashUtil;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository repository;

    private PasswordHashUtil passwordHashUtil;
    private UserServiceImpl service;

    @BeforeEach
    void setUp() {
        passwordHashUtil = new PasswordHashUtil(new BCryptPasswordEncoder());
        service = new UserServiceImpl(repository, passwordHashUtil);
    }

    @Test
    void shouldChangePasswordWhenNewPasswordMeetsAllRules() {
        UUID userId = UUID.randomUUID();
        User user = buildUser("Current@123");
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("Current@123");
        request.setNewPassword("Better@456");

        given(repository.findById(userId)).willReturn(Optional.of(user));
        given(repository.save(any(User.class))).willAnswer(invocation -> invocation.getArgument(0));

        assertDoesNotThrow(() -> service.changeMyPassword(userId, request));

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(repository).save(userCaptor.capture());
        assertTrue(passwordHashUtil.matches("Better@456", userCaptor.getValue().getPassword()));
        assertNotNull(userCaptor.getValue().getPasswordChangedAt());
    }

    @Test
    void shouldReturnUsersWhenSearchingByName() {
        User firstUser = buildUser("Rose Dias", "rose@example.com", "rosedias", "Current@123");
        User secondUser = buildUser("Rose Dias Silva", "rose.silva@example.com", "rosesilva", "Current@123");

        given(repository.findByNameContaining("Rose")).willReturn(List.of(firstUser, secondUser));

        UserSearchResponseDTO users = service.findByName("Rose");

        assertEquals(2, users.total());
        assertEquals(2, users.data().size());
        assertEquals("Rose Dias", users.data().get(0).name());
        assertEquals("rose@example.com", users.data().get(0).email());
        assertEquals("Rose Dias Silva", users.data().get(1).name());
        assertEquals("rose.silva@example.com", users.data().get(1).email());
    }

    @Test
    void shouldReturnUsersWhenSearchingByPartialName() {
        User maria = buildUser("Maria Souza", "maria@example.com", "maria", "Current@123");
        User marcos = buildUser("Marcos Lima", "marcos@example.com", "marcos", "Current@123");

        given(repository.findByNameContaining("Mar")).willReturn(List.of(maria, marcos));

        UserSearchResponseDTO users = service.findByName("Mar");

        assertEquals(2, users.total());
        assertEquals("Maria Souza", users.data().get(0).name());
        assertEquals("Marcos Lima", users.data().get(1).name());
    }

    @Test
    void shouldReturnEmptyListWhenSearchingByNameWithoutMatches() {
        given(repository.findByNameContaining("unknown")).willReturn(List.of());

        UserSearchResponseDTO users = service.findByName("unknown");

        assertEquals(0, users.total());
        assertTrue(users.data().isEmpty());
    }

    @Test
    void shouldReturnUsersWhenSearchingByNameIgnoringCase() {
        User maria = buildUser("Maria Souza", "maria@example.com", "maria", "Current@123");

        given(repository.findByNameContaining("maria")).willReturn(List.of(maria));

        UserSearchResponseDTO users = service.findByName("maria");

        assertEquals(1, users.total());
        assertEquals("Maria Souza", users.data().get(0).name());
        assertEquals("maria@example.com", users.data().get(0).email());
    }

    @Test
    void shouldThrowUnauthorizedWhenCurrentPasswordIsIncorrect() {
        UUID userId = UUID.randomUUID();
        User user = buildUser("Current@123");
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("Wrong@123");
        request.setNewPassword("Better@456");

        given(repository.findById(userId)).willReturn(Optional.of(user));

        UnauthorizedException exception = assertThrows(UnauthorizedException.class,
                () -> service.changeMyPassword(userId, request));

        assertTrue(exception.getMessage().contains("Current password is incorrect"));
    }

    @Test
    void shouldThrowUnprocessableWhenNewPasswordViolatesComplexityRules() {
        UUID userId = UUID.randomUUID();
        User user = buildUser("Current@123");
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("Current@123");
        request.setNewPassword("short");

        given(repository.findById(userId)).willReturn(Optional.of(user));

        UnprocessableOperationException exception = assertThrows(UnprocessableOperationException.class,
                () -> service.changeMyPassword(userId, request));

        assertTrue(exception.getMessage().contains("at least 8 characters"));
        assertTrue(exception.getMessage().contains("one uppercase letter"));
        assertTrue(exception.getMessage().contains("one number"));
        assertTrue(exception.getMessage().contains("one special character"));
    }

    @Test
    void shouldThrowUnprocessableWhenNewPasswordMatchesCurrentPassword() {
        UUID userId = UUID.randomUUID();
        User user = buildUser("Current@123");
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("Current@123");
        request.setNewPassword("Current@123");

        given(repository.findById(userId)).willReturn(Optional.of(user));

        UnprocessableOperationException exception = assertThrows(UnprocessableOperationException.class,
                () -> service.changeMyPassword(userId, request));

        assertTrue(exception.getMessage().contains("different from current password"));
    }

    @Test
    void shouldDeleteExistingUserSuccessfully() {
        UUID userId = UUID.randomUUID();
        User user = buildUser("Current@123");

        given(repository.findById(userId)).willReturn(Optional.of(user));

        assertDoesNotThrow(() -> service.deleteUser(userId));

        verify(repository).deleteById(userId);
    }

    @Test
    void shouldThrowNotFoundWhenDeletingUnknownUser() {
        UUID userId = UUID.randomUUID();

        given(repository.findById(userId)).willReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> service.deleteUser(userId));

        assertTrue(exception.getMessage().contains("User not found"));
        verify(repository, never()).deleteById(userId);
    }

    private User buildUser(String rawPassword) {
        return buildUser("Rose Dias", "rose@example.com", "rosedias", rawPassword);
    }

    private User buildUser(String name, String email, String login, String rawPassword) {
        return User.restore(
                UUID.randomUUID(),
                name,
                email,
                login,
                passwordHashUtil.hash(rawPassword),
                "Rua Central",
                UserType.CUSTOMER,
                java.time.LocalDateTime.now(),
                null
        );
    }
}
