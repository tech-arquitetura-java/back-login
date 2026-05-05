package com.inpro.users.controller;

import com.inpro.users.domain.exception.ResourceNotFoundException;
import com.inpro.users.domain.exception.UnauthorizedException;
import com.inpro.users.dto.request.LoginRequest;
import com.inpro.users.dto.response.LoginResponse;
import com.inpro.users.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
        try {
            authService.authenticate(request.login(), request.password());
            return ResponseEntity.ok(new LoginResponse("Login successful"));
        } catch (ResourceNotFoundException | UnauthorizedException ex) {
            throw new UnauthorizedException("Invalid login or password");
        }
    }
}
