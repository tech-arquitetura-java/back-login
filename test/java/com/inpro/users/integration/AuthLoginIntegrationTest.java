package com.inpro.users.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inpro.users.domain.enums.UserType;
import com.inpro.users.dto.v1.request.LoginRequest;
import com.inpro.users.repository.JpaUserRepository;
import com.inpro.users.repository.entity.UserEntity;
import com.inpro.users.util.PasswordHashUtil;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AuthLoginIntegrationTest {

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
    void shouldReturnOkWhenLoginAndPasswordAreValid() throws Exception {
        persistUser("rosedias", "Password@123");
        LoginRequest request = new LoginRequest("rosedias", "Password@123");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Login successful"));
    }

    @Test
    void shouldReturnUnauthorizedWhenLoginDoesNotExist() throws Exception {
        LoginRequest request = new LoginRequest("unknown", "Password@123");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.title").value("Não autorizado"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.detail").value("Credenciais inválidas"));
    }

    @Test
    void shouldReturnUnauthorizedWhenPasswordIsIncorrect() throws Exception {
        persistUser("rosedias", "Password@123");
        LoginRequest request = new LoginRequest("rosedias", "Wrong@123");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.title").value("Não autorizado"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.detail").value("Credenciais inválidas"));
    }

    private UserEntity persistUser(String login, String rawPassword) {
        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setName("Rose Dias");
        user.setEmail(login + "@example.com");
        user.setLogin(login);
        user.setPassword(passwordHashUtil.hash(rawPassword));
        user.setAddress("Rua Central");
        user.setUserType(UserType.CUSTOMER);
        user.setLastModifiedAt(LocalDateTime.now());
        user.setPasswordChangedAt(null);
        return jpaUserRepository.save(user);
    }
}
