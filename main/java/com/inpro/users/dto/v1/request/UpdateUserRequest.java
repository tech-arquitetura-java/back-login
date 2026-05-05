package com.inpro.users.dto.v1.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public class UpdateUserRequest {

    @NotBlank
    @Schema(example = "Rose Dias")
    private String name;

    @NotBlank
    @Schema(example = "rosedias")
    private String login;

    @Schema(example = "Rua Central")
    private String address;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
