package com.inpro.users.repository;

import com.inpro.users.domain.model.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    User save(User user);

    Optional<User> findByEmail(String email);

    Optional<User> findByLogin(String login);

    Optional<User> findById(UUID id);

    void deleteById(UUID id);

    List<User> findAll();

    List<User> findByNameContaining(String name);

    boolean existsByEmail(String email);

    boolean existsByLogin(String login);
}
