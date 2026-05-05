package com.inpro.users.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.inpro.users.domain.enums.UserType;
import com.inpro.users.repository.entity.UserEntity;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class JpaUserRepositoryTest {

    private static final String TEST_PASSWORD_HASH =
            "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";

    @Autowired
    private JpaUserRepository repository;

    @Test
    void shouldFindUserByLogin() {
        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setName("Ana Costa");
        user.setEmail("ana.costa@example.com");
        user.setLogin("anacosta");
        user.setPassword(TEST_PASSWORD_HASH);
        user.setAddress("Rua Central");
        user.setUserType(UserType.CUSTOMER);
        user.setLastModifiedAt(LocalDateTime.now());

        repository.save(user);

        Optional<UserEntity> foundUser = repository.findByLogin("anacosta");

        assertThat(foundUser)
                .isPresent()
                .get()
                .extracting(UserEntity::getLogin, UserEntity::getPassword)
                .containsExactly("anacosta", TEST_PASSWORD_HASH);
    }
}
