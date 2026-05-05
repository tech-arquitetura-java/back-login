package com.inpro.users.domain.model;

import com.inpro.users.domain.enums.UserType;
import com.inpro.users.domain.exception.ValidationException;
import java.time.LocalDateTime;
import java.util.UUID;

public class User {

    private UUID id;
    private String name;
    private String email;
    private String login;
    private String password;
    private String address;
    private UserType userType;
    private LocalDateTime lastModifiedAt;
    private LocalDateTime passwordChangedAt;

    public User(String name, String email, String login, String password, String address, UserType userType) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.email = email;
        this.login = login;
        this.password = password;
        this.address = address;
        this.userType = userType;
        this.lastModifiedAt = LocalDateTime.now();

        validate();
    }

    private User() {
    }

    public static User restore(UUID id, String name, String email, String login, String password,
            String address, UserType userType, LocalDateTime lastModifiedAt, LocalDateTime passwordChangedAt) {
        User user = new User();
        user.id = id;
        user.name = name;
        user.email = email;
        user.login = login;
        user.password = password;
        user.address = address;
        user.userType = userType;
        user.lastModifiedAt = lastModifiedAt;
        user.passwordChangedAt = passwordChangedAt;
        user.validate();
        return user;
    }

    public void updateUserData(String name, String login, String address) {
        validateName(name);
        validateLogin(login);

        this.name = name;
        this.login = login;
        this.address = address;
        updateLastModified();
    }

    public void changePassword(String encodedPassword) {
        validatePassword(encodedPassword);
        this.password = encodedPassword;
        this.passwordChangedAt = LocalDateTime.now();
        updateLastModified();
    }

    private void validate() {
        validateEmail(email);
        validateName(name);
        validateLogin(login);
    }

    private void validateEmail(String value) {
        if (value == null || value.isBlank() || !value.contains("@")) {
            throw new ValidationException("Invalid email");
        }
    }

    private void validateName(String value) {
        if (value == null || value.isBlank()) {
            throw new ValidationException("Name is required");
        }
    }

    private void validateLogin(String value) {
        if (value == null || value.isBlank()) {
            throw new ValidationException("Login is required");
        }
    }

    private void validatePassword(String value) {
        if (value == null || value.isBlank()) {
            throw new ValidationException("Password is required");
        }
    }

    public void updateLastModified() {
        this.lastModifiedAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public String getAddress() {
        return address;
    }

    public UserType getUserType() {
        return userType;
    }

    public LocalDateTime getLastModifiedAt() {
        return lastModifiedAt;
    }

    public LocalDateTime getPasswordChangedAt() {
        return passwordChangedAt;
    }
}
