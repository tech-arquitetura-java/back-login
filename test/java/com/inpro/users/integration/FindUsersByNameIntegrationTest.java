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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FindUsersByNameIntegrationTest {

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
    void shouldReturnUsersMatchingName() throws Exception {
        persistUser("Rose Dias", "rose-one@example.com", "rosedias1");
        persistUser("ROSE Silva", "rose-two@example.com", "rosesilva2");
        persistUser("Maria Souza", "maria@example.com", "mariasouza");

        mockMvc.perform(get("/api/v1/users").param("name", "rose"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].name").value("Rose Dias"))
                .andExpect(jsonPath("$.data[0].email").value("rose-one@example.com"))
                .andExpect(jsonPath("$.data[1].name").value("ROSE Silva"))
                .andExpect(jsonPath("$.data[1].email").value("rose-two@example.com"));
    }

    @Test
    void shouldReturnEmptyListWhenNoUserMatchesName() throws Exception {
        persistUser("Maria Souza", "maria@example.com", "mariasouza");

        mockMvc.perform(get("/api/v1/users").param("name", "joao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.data.length()").value(0));
    }

    @Test
    void shouldReturnUsersWhenSearchingByNameWithSpecialCharacters() throws Exception {
        persistUser("Ana-Maria D'Avila", "ana@example.com", "anamaria");
        persistUser("Carlos Souza", "carlos@example.com", "carlossouza");

        mockMvc.perform(get("/api/v1/users").param("name", "D'A"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].name").value("Ana-Maria D'Avila"))
                .andExpect(jsonPath("$.data[0].email").value("ana@example.com"));
    }

    private UserEntity persistUser(String name, String email, String login) {
        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setName(name);
        user.setEmail(email);
        user.setLogin(login);
        user.setPassword(TEST_PASSWORD_HASH);
        user.setAddress("Rua Central");
        user.setUserType(UserType.CUSTOMER);
        user.setLastModifiedAt(LocalDateTime.now());
        user.setPasswordChangedAt(null);
        return jpaUserRepository.save(user);
    }
}
