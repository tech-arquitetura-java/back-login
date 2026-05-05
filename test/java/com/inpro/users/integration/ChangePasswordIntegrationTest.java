package com.inpro.users.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inpro.users.domain.enums.UserType;
import com.inpro.users.dto.v1.request.ChangePasswordRequest;
import com.inpro.users.repository.JpaUserRepository;
import com.inpro.users.repository.entity.UserEntity;
import com.inpro.users.util.PasswordHashUtil;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ChangePasswordIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JpaUserRepository jpaUserRepository;

    @Autowired
    private PasswordHashUtil passwordHashUtil;

    @BeforeEach
    void setUp() {
        jpaUserRepository.deleteAll();
    }

    @Test
    void shouldChangePasswordAndPersistNewHashAndTimestamp() throws Exception {
        UserEntity user = persistUser("Current@123");
        Principal principal = () -> user.getId().toString();

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("Current@123");
        request.setNewPassword("Better@456");

        mockMvc.perform(patch("/api/v1/users/me/password")
                        .principal(principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNoContent());

        UserEntity updatedUser = jpaUserRepository.findById(user.getId()).orElseThrow();
        assertTrue(passwordHashUtil.matches("Better@456", updatedUser.getPassword()));
        assertNotNull(updatedUser.getPasswordChangedAt());
        assertTrue(updatedUser.getPasswordChangedAt().isAfter(user.getLastModifiedAt())
                || updatedUser.getPasswordChangedAt().isEqual(user.getLastModifiedAt()));
    }

    @Test
    void shouldReturnUnauthorizedWhenCurrentPasswordIsIncorrect() throws Exception {
        UserEntity user = persistUser("Current@123");
        Principal principal = () -> user.getId().toString();

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("Wrong@123");
        request.setNewPassword("Better@456");

        mockMvc.perform(patch("/api/v1/users/me/password")
                        .principal(principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Não autorizado"))
                .andExpect(jsonPath("$.detail").value("Current password is incorrect"))
                .andExpect(jsonPath("$.status").value(401));

        UserEntity unchangedUser = jpaUserRepository.findById(user.getId()).orElseThrow();
        assertEquals(user.getPassword(), unchangedUser.getPassword());
        assertNull(unchangedUser.getPasswordChangedAt());
    }

    @Test
    void shouldReturnUnprocessableEntityWhenNewPasswordViolatesRules() throws Exception {
        UserEntity user = persistUser("Current@123");
        Principal principal = () -> user.getId().toString();

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("Current@123");
        request.setNewPassword("weak");

        mockMvc.perform(patch("/api/v1/users/me/password")
                        .principal(principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.title").value("Operação inválida"))
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("at least 8 characters")))
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("one uppercase letter")))
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("one number")))
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("one special character")))
                .andExpect(jsonPath("$.status").value(422));

        UserEntity unchangedUser = jpaUserRepository.findById(user.getId()).orElseThrow();
        assertEquals(user.getPassword(), unchangedUser.getPassword());
        assertNull(unchangedUser.getPasswordChangedAt());
    }

    private UserEntity persistUser(String rawPassword) {
        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setName("Rose Dias");
        user.setEmail("rose+" + UUID.randomUUID() + "@example.com");
        user.setLogin("rosedias-" + UUID.randomUUID());
        user.setPassword(passwordHashUtil.hash(rawPassword));
        user.setAddress("Rua Central");
        user.setUserType(UserType.CUSTOMER);
        user.setLastModifiedAt(LocalDateTime.now().minusMinutes(1));
        user.setPasswordChangedAt(null);
        return jpaUserRepository.save(user);
    }
}
