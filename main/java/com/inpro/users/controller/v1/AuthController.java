package com.inpro.users.controller.v1;

import com.inpro.users.dto.v1.request.LoginRequest;
import com.inpro.users.dto.v1.response.LoginResponse;
import com.inpro.users.service.v1.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
        authService.authenticate(request.login(), request.password());
        return ResponseEntity.ok(new LoginResponse("Login successful"));
    }
}
