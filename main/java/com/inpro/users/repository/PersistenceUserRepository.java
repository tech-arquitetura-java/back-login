package com.inpro.users.repository;

import com.inpro.users.domain.model.User;
import com.inpro.users.mapper.UserMapper;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class PersistenceUserRepository implements UserRepository {

    private final JpaUserRepository jpa;

    public PersistenceUserRepository(JpaUserRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public User save(User user) {
        return UserMapper.toDomain(jpa.save(UserMapper.toEntity(user)));
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jpa.findByEmail(email).map(UserMapper::toDomain);
    }

    @Override
    public Optional<User> findByLogin(String login) {
        return jpa.findByLogin(login).map(UserMapper::toDomain);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return jpa.findById(id).map(UserMapper::toDomain);
    }

    @Override
    public void deleteById(UUID id) {
        jpa.deleteById(id);
    }

    @Override
    public List<User> findAll() {
        return jpa.findAll().stream().map(UserMapper::toDomain).toList();
    }

    @Override
    public List<User> findByNameContaining(String name) {
        return jpa.findByNameContainingIgnoreCase(name).stream().map(UserMapper::toDomain).toList();
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpa.existsByEmail(email);
    }

    @Override
    public boolean existsByLogin(String login) {
        return jpa.existsByLogin(login);
    }
}
