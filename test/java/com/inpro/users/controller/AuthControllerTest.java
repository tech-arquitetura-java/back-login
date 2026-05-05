package com.inpro.users.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inpro.users.domain.exception.SenhaInvalidaException;
import com.inpro.users.domain.exception.UsuarioNaoEncontradoException;
import com.inpro.users.controller.v1.AuthController;
import com.inpro.users.dto.v1.request.LoginRequest;
import com.inpro.users.service.v1.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @Test
    void shouldReturnOkWhenCredentialsAreValid() throws Exception {
        LoginRequest request = new LoginRequest("rosedias", "Password@123");

        given(authService.authenticate("rosedias", "Password@123")).willReturn(true);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Login successful"));
    }

    @Test
    void shouldReturnStandardUnauthorizedWhenLoginDoesNotExist() throws Exception {
        LoginRequest request = new LoginRequest("unknown", "Password@123");

        given(authService.authenticate(eq("unknown"), eq("Password@123")))
                .willThrow(new UsuarioNaoEncontradoException("Login not found"));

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
    void shouldReturnStandardUnauthorizedWhenPasswordIsIncorrect() throws Exception {
        LoginRequest request = new LoginRequest("rosedias", "Wrong@123");

        given(authService.authenticate(eq("rosedias"), eq("Wrong@123")))
                .willThrow(new SenhaInvalidaException("Password is incorrect"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.title").value("Não autorizado"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.detail").value("Credenciais inválidas"));
    }
}
