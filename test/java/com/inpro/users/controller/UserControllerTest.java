package com.inpro.users.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inpro.users.controller.v1.UserController;
import com.inpro.users.domain.enums.UserType;
import com.inpro.users.domain.exception.ResourceNotFoundException;
import com.inpro.users.domain.exception.UnauthorizedException;
import com.inpro.users.domain.exception.UnprocessableOperationException;
import com.inpro.users.dto.v1.request.ChangePasswordRequest;
import com.inpro.users.dto.v1.request.UpdateUserRequest;
import com.inpro.users.dto.v1.response.UserSearchItemResponseDTO;
import com.inpro.users.dto.v1.response.UserSearchResponseDTO;
import com.inpro.users.dto.v1.response.UserResponseDTO;
import com.inpro.users.service.v1.UserService;
import java.time.LocalDateTime;
import java.util.List;
import java.security.Principal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willDoNothing;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @Test
    void shouldReturnUsersWhenSearchingByName() throws Exception {
        UserSearchResponseDTO response = new UserSearchResponseDTO(
                List.of(
                        new UserSearchItemResponseDTO(UUID.randomUUID(), "Rose Dias", "rose.one@example.com"),
                        new UserSearchItemResponseDTO(UUID.randomUUID(), "Rose Dias Silva", "rose.two@example.com")
                ),
                2
        );

        given(userService.findByName("rose")).willReturn(response);

        mockMvc.perform(get("/api/v1/users").param("name", "rose"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].name").value("Rose Dias"))
                .andExpect(jsonPath("$.data[0].email").value("rose.one@example.com"))
                .andExpect(jsonPath("$.data[1].name").value("Rose Dias Silva"))
                .andExpect(jsonPath("$.data[1].email").value("rose.two@example.com"));

        verify(userService).findByName("rose");
    }

    @Test
    void shouldReturnEmptyListWhenSearchingByNameWithoutMatches() throws Exception {
        given(userService.findByName("unknown")).willReturn(new UserSearchResponseDTO(List.of(), 0));

        mockMvc.perform(get("/api/v1/users").param("name", "unknown"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.data.length()").value(0));

        verify(userService).findByName("unknown");
    }

    @Test
    void shouldReturnInternalServerErrorWhenUnexpectedExceptionOccurs() throws Exception {
        given(userService.findByName("rose")).willThrow(new RuntimeException("Database unavailable"));

        mockMvc.perform(get("/api/v1/users").param("name", "rose"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.title").value("Erro interno"))
                .andExpect(jsonPath("$.detail").value("Ocorreu um erro inesperado"))
                .andExpect(jsonPath("$.status").value(500));

        verify(userService).findByName("rose");
    }

    @Test
    void shouldUpdateUserWhenRequestIsValid() throws Exception {
        UUID userId = UUID.randomUUID();
        UpdateUserRequest request = new UpdateUserRequest();
        request.setName("Rose Dias");
        request.setLogin("rosedias");
        request.setAddress("Rua Central");

        UserResponseDTO response = new UserResponseDTO();
        response.setId(userId);
        response.setName("Rose Dias");
        response.setEmail("rose@example.com");
        response.setLogin("rosedias");
        response.setAddress("Rua Central");
        response.setUserType(UserType.CUSTOMER);
        response.setLastModifiedAt(LocalDateTime.of(2026, 5, 4, 21, 30));

        given(userService.updateUser(eq(userId), any(UpdateUserRequest.class))).willReturn(response);

        mockMvc.perform(put("/api/v1/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.name").value("Rose Dias"))
                .andExpect(jsonPath("$.email").value("rose@example.com"))
                .andExpect(jsonPath("$.login").value("rosedias"))
                .andExpect(jsonPath("$.address").value("Rua Central"))
                .andExpect(jsonPath("$.userType").value("CUSTOMER"))
                .andExpect(jsonPath("$.lastModifiedAt").value("2026-05-04T21:30:00"));

        verify(userService).updateUser(eq(userId), any(UpdateUserRequest.class));
    }

    @Test
    void shouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        UUID userId = UUID.randomUUID();
        UpdateUserRequest request = new UpdateUserRequest();
        request.setName("Rose Dias");
        request.setLogin("rosedias");
        request.setAddress("Rua Central");

        given(userService.updateUser(eq(userId), any(UpdateUserRequest.class)))
                .willThrow(new ResourceNotFoundException("User not found"));

        mockMvc.perform(put("/api/v1/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.detail").value("User not found"))
                .andExpect(jsonPath("$.status").value(404));

        verify(userService).updateUser(eq(userId), any(UpdateUserRequest.class));
    }

    @Test
    void shouldReturnBadRequestWhenValidationFails() throws Exception {
        UUID userId = UUID.randomUUID();
        String invalidPayload = """
                {
                  "name": "",
                  "login": "",
                  "address": "Rua Central"
                }
                """;

        mockMvc.perform(put("/api/v1/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Erro de validação"))
                .andExpect(jsonPath("$.detail").exists())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(userService);
    }

    @Test
    void shouldReturnNoContentWhenPasswordChangesSuccessfully() throws Exception {
        UUID userId = UUID.randomUUID();
        Principal principal = () -> userId.toString();
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("old-password");
        request.setNewPassword("new-password");

        willDoNothing().given(userService).changeMyPassword(eq(userId), any(ChangePasswordRequest.class));

        mockMvc.perform(patch("/api/v1/users/me/password")
                        .principal(principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNoContent());

        verify(userService).changeMyPassword(eq(userId), any(ChangePasswordRequest.class));
    }

    @Test
    void shouldReturnUnauthorizedWhenCurrentPasswordIsIncorrect() throws Exception {
        UUID userId = UUID.randomUUID();
        Principal principal = () -> userId.toString();
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("wrong-password");
        request.setNewPassword("new-password");

        willThrow(new UnauthorizedException("Current password is incorrect"))
                .given(userService)
                .changeMyPassword(eq(userId), any(ChangePasswordRequest.class));

        mockMvc.perform(patch("/api/v1/users/me/password")
                        .principal(principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Não autorizado"))
                .andExpect(jsonPath("$.detail").value("Current password is incorrect"))
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void shouldReturnUnprocessableEntityWhenNewPasswordMatchesCurrentPassword() throws Exception {
        UUID userId = UUID.randomUUID();
        Principal principal = () -> userId.toString();
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("same-password");
        request.setNewPassword("same-password");

        willThrow(new UnprocessableOperationException("New password must be different from current password"))
                .given(userService)
                .changeMyPassword(eq(userId), any(ChangePasswordRequest.class));

        mockMvc.perform(patch("/api/v1/users/me/password")
                        .principal(principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.title").value("Operação inválida"))
                .andExpect(jsonPath("$.detail").value("New password must be different from current password"))
                .andExpect(jsonPath("$.status").value(422));
    }

    @Test
    void shouldReturnBadRequestWhenPasswordPayloadIsInvalid() throws Exception {
        UUID userId = UUID.randomUUID();
        Principal principal = () -> userId.toString();
        String invalidPayload = """
                {
                  "currentPassword": "",
                  "newPassword": ""
                }
                """;

        mockMvc.perform(patch("/api/v1/users/me/password")
                        .principal(principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Erro de validação"))
                .andExpect(jsonPath("$.detail").exists())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(userService);
    }

    @Test
    void shouldReturnNoContentWhenUserIsDeletedSuccessfully() throws Exception {
        UUID userId = UUID.randomUUID();

        willDoNothing().given(userService).deleteUser(userId);

        mockMvc.perform(delete("/api/v1/users/{id}", userId))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(userService).deleteUser(userId);
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMissingUser() throws Exception {
        UUID userId = UUID.randomUUID();

        willThrow(new ResourceNotFoundException("User not found"))
                .given(userService)
                .deleteUser(userId);

        mockMvc.perform(delete("/api/v1/users/{id}", userId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.detail").value("User not found"))
                .andExpect(jsonPath("$.status").value(404));
    }

    private UserResponseDTO buildUserResponse(String name, String email, String login) {
        UserResponseDTO response = new UserResponseDTO();
        response.setId(UUID.randomUUID());
        response.setName(name);
        response.setEmail(email);
        response.setLogin(login);
        response.setAddress("Rua Central");
        response.setUserType(UserType.CUSTOMER);
        response.setLastModifiedAt(LocalDateTime.of(2026, 5, 4, 21, 30));
        return response;
    }
}
