package com.inpro.users.repository;

import com.inpro.users.repository.entity.UserEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaUserRepository extends JpaRepository<UserEntity, UUID> {

    boolean existsByEmail(String email);

    boolean existsByLogin(String login);

    Optional<UserEntity> findByEmail(String email);

    java.util.List<UserEntity> findByNameContainingIgnoreCase(String name);
}
