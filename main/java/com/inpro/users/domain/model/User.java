package com.inpro.users.domain.model;

import com.inpro.users.domain.enums.UserType;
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
            String address, UserType userType, LocalDateTime lastModifiedAt) {
        User user = new User();
        user.id = id;
        user.name = name;
        user.email = email;
        user.login = login;
        user.password = password;
        user.address = address;
        user.userType = userType;
        user.lastModifiedAt = lastModifiedAt;
        user.validate();
        return user;
    }

    private void validate() {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email");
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
}
