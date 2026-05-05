package com.inpro.users.integration;

import com.inpro.users.domain.enums.UserType;
import com.inpro.users.repository.JpaUserRepository;
import com.inpro.users.repository.entity.UserEntity;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DeleteUserIntegrationTest {

    private static final String TEST_PASSWORD_HASH =
            "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JpaUserRepository jpaUserRepository;

    @BeforeEach
    void setUp() {
        jpaUserRepository.deleteAll();
    }

    @Test
    void shouldDeleteUserFromDatabase() throws Exception {
        UserEntity user = persistUser();

        mockMvc.perform(delete("/api/v1/users/{id}", user.getId()))
                .andExpect(status().isNoContent());

        assertFalse(jpaUserRepository.findById(user.getId()).isPresent());
    }

    @Test
    void shouldReturnNotFoundWhenDeletingUnknownUser() throws Exception {
        UUID unknownId = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/users/{id}", unknownId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.detail").value("User not found"))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldReturnNotFoundWhenDeletingUserAlreadyRemoved() throws Exception {
        UserEntity user = persistUser();

        mockMvc.perform(delete("/api/v1/users/{id}", user.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/v1/users/{id}", user.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.detail").value("User not found"))
                .andExpect(jsonPath("$.status").value(404));
    }

    private UserEntity persistUser() {
        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setName("Rose Dias");
        user.setEmail("delete+" + UUID.randomUUID() + "@example.com");
        user.setLogin("delete-" + UUID.randomUUID());
        user.setPassword(TEST_PASSWORD_HASH);
        user.setAddress("Rua Central");
        user.setUserType(UserType.CUSTOMER);
        user.setLastModifiedAt(LocalDateTime.now());
        user.setPasswordChangedAt(null);
        return jpaUserRepository.save(user);
    }
}
