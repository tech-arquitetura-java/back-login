package com.inpro.users.mapper;

import com.inpro.users.domain.model.User;
import com.inpro.users.dto.v1.request.UserRequestDTO;
import com.inpro.users.dto.v1.response.UserResponse;
import com.inpro.users.dto.v1.response.UserSearchItemResponseDTO;
import com.inpro.users.dto.v1.response.UserResponseDTO;
import com.inpro.users.repository.entity.UserEntity;

public final class UserMapper {

    private UserMapper() {
    }

    public static User toEntity(UserRequestDTO dto, String encodedPassword) {
        return new User(
                dto.getName(),
                dto.getEmail(),
                dto.getLogin(),
                encodedPassword,
                dto.getAddress(),
                dto.getUserType()
        );
    }

    public static UserResponseDTO toResponse(User user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setLogin(user.getLogin());
        dto.setAddress(user.getAddress());
        dto.setUserType(user.getUserType());
        dto.setLastModifiedAt(user.getLastModifiedAt());
        return dto;
    }

    public static UserSearchItemResponseDTO toSearchItemResponse(User user) {
        return new UserSearchItemResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }

    public static UserEntity toEntity(User domain) {
        UserEntity entity = new UserEntity();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setEmail(domain.getEmail());
        entity.setLogin(domain.getLogin());
        entity.setPassword(domain.getPassword());
        entity.setAddress(domain.getAddress());
        entity.setUserType(domain.getUserType());
        entity.setLastModifiedAt(domain.getLastModifiedAt());
        entity.setPasswordChangedAt(domain.getPasswordChangedAt());
        return entity;
    }

    public static User toDomain(UserEntity entity) {
        return User.restore(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getLogin(),
                entity.getPassword(),
                entity.getAddress(),
                entity.getUserType(),
                entity.getLastModifiedAt(),
                entity.getPasswordChangedAt()
        );
    }

    public static UserResponse toRecord(User domain) {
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
