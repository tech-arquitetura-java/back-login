package com.inpro.users.mapper;

import com.inpro.users.domain.model.User;
import com.inpro.users.dto.response.UserResponse;
import com.inpro.users.repository.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserEntity toEntity(User domain) {
        UserEntity entity = new UserEntity();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setEmail(domain.getEmail());
        entity.setLogin(domain.getLogin());
        entity.setPassword(domain.getPassword());
        entity.setAddress(domain.getAddress());
        entity.setUserType(domain.getUserType());
        entity.setLastModifiedAt(domain.getLastModifiedAt());
        return entity;
    }

    public User toDomain(UserEntity entity) {
        return User.restore(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getLogin(),
                entity.getPassword(),
                entity.getAddress(),
                entity.getUserType(),
                entity.getLastModifiedAt()
        );
    }

    public UserResponse toResponse(User domain) {
        return new UserResponse(
                domain.getId(),
                domain.getName(),
                domain.getEmail(),
                domain.getLogin(),
                domain.getAddress(),
                domain.getUserType(),
                domain.getLastModifiedAt()
        );
    }
}
