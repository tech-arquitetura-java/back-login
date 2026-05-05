package com.inpro.users.dto.v1.request;

import com.inpro.users.domain.enums.UserType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class UserRequestDTO {

    @NotBlank(message = "Nome é obrigatório")
    @Schema(example = "Rose Dias")
    private String name;

    @NotBlank(message = "E-mail é obrigatório")
    @Email(message = "E-mail inválido")
    @Schema(example = "rose@example.com")
    private String email;

    @NotBlank(message = "Login é obrigatório")
    @Schema(example = "rosedias")
    private String login;

    @NotBlank(message = "Senha é obrigatória")
    @Schema(example = "Password@123")
    private String password;

    @NotBlank(message = "Endereço é obrigatório")
    @Schema(example = "Rua Central")
    private String address;

    @NotNull(message = "Tipo de utilizador é obrigatório")
    @Schema(example = "CUSTOMER")
    private UserType userType;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public UserType getUserType() {
        return userType;
    }

    public void setUserType(UserType userType) {
        this.userType = userType;
    }
}
