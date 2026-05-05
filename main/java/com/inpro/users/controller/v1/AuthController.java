package com.inpro.users.controller.v1;

import com.inpro.users.dto.v1.request.LoginRequest;
import com.inpro.users.dto.v1.response.LoginResponse;
import com.inpro.users.dto.v1.response.ProblemDetail;
import com.inpro.users.service.v1.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Autenticação", description = "Endpoints de login")
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(
            summary = "Realiza login",
            description = "Valida login e senha para autenticação do usuário.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = LoginRequest.class),
                            examples = @ExampleObject(
                                    name = "Login válido",
                                    value = "{\"login\":\"rosedias\",\"password\":\"Password@123\"}"
                            )
                    )
            ),
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Credenciais válidas",
                            content = @Content(
                                    schema = @Schema(implementation = LoginResponse.class),
                                    examples = @ExampleObject(value = "{\"message\":\"Login successful\"}")
                            )
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "Credenciais inválidas",
                            content = @Content(
                                    schema = @Schema(implementation = ProblemDetail.class),
                                    examples = @ExampleObject(value = "{\"type\":\"about:blank\",\"title\":\"Não autorizado\",\"status\":401,\"detail\":\"Credenciais inválidas\"}")
                            )
                    )
            }
    )
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
        authService.authenticate(request.login(), request.password());
        return ResponseEntity.ok(new LoginResponse("Login successful"));
    }
}
