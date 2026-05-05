package com.inpro.users.controller.v1;

import com.inpro.users.domain.exception.UnauthorizedException;
import com.inpro.users.dto.v1.request.ChangePasswordRequest;
import com.inpro.users.dto.v1.request.UpdateUserRequest;
import com.inpro.users.dto.v1.request.UserRequestDTO;
import com.inpro.users.dto.v1.response.ProblemDetail;
import com.inpro.users.dto.v1.response.UserResponseDTO;
import com.inpro.users.dto.v1.response.UserSearchResponseDTO;
import com.inpro.users.service.v1.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Usuarios", description = "Endpoints de gerenciamento de usuarios")
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @Operation(
            summary = "Cria usuario",
            description = "Registra um novo usuario com login e senha.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = UserRequestDTO.class),
                            examples = @ExampleObject(value = "{\"name\":\"Rose Dias\",\"email\":\"rose@example.com\",\"login\":\"rosedias\",\"password\":\"Password@123\",\"address\":\"Rua Central\",\"userType\":\"CUSTOMER\"}")
                    )
            ),
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Usuario criado",
                            content = @Content(
                                    schema = @Schema(implementation = UserResponseDTO.class),
                                    examples = @ExampleObject(value = "{\"id\":\"11111111-1111-1111-1111-111111111111\",\"name\":\"Rose Dias\",\"email\":\"rose@example.com\",\"login\":\"rosedias\",\"address\":\"Rua Central\",\"userType\":\"CUSTOMER\",\"lastModifiedAt\":\"2026-05-05T10:00:00\"}")
                            )
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Dados invalidos",
                            content = @Content(
                                    schema = @Schema(implementation = ProblemDetail.class),
                                    examples = @ExampleObject(value = "{\"type\":\"about:blank\",\"title\":\"Dados invalidos\",\"status\":400,\"detail\":\"Campo obrigatorio ausente\"}")
                            )
                    ),
                    @ApiResponse(
                            responseCode = "422",
                            description = "Regra de negocio violada",
                            content = @Content(
                                    schema = @Schema(implementation = ProblemDetail.class),
                                    examples = @ExampleObject(value = "{\"type\":\"about:blank\",\"title\":\"Erro de negocio\",\"status\":422,\"detail\":\"E-mail ja cadastrado\"}")
                            )
                    )
            }
    )
    @PostMapping
    public UserResponseDTO create(@RequestBody @Valid UserRequestDTO request) {
        return service.createUser(request);
    }

    @Operation(
            summary = "Busca usuario por id",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Usuario encontrado",
                            content = @Content(
                                    schema = @Schema(implementation = UserResponseDTO.class),
                                    examples = @ExampleObject(value = "{\"id\":\"11111111-1111-1111-1111-111111111111\",\"name\":\"Rose Dias\",\"email\":\"rose@example.com\",\"login\":\"rosedias\",\"address\":\"Rua Central\",\"userType\":\"CUSTOMER\",\"lastModifiedAt\":\"2026-05-05T10:00:00\"}")
                            )
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Usuario nao encontrado",
                            content = @Content(
                                    schema = @Schema(implementation = ProblemDetail.class),
                                    examples = @ExampleObject(value = "{\"type\":\"about:blank\",\"title\":\"Recurso nao encontrado\",\"status\":404,\"detail\":\"Usuario nao encontrado\"}")
                            )
                    )
            }
    )
    @GetMapping("/{id}")
    public UserResponseDTO findById(@Parameter(example = "11111111-1111-1111-1111-111111111111") @PathVariable UUID id) {
        return service.findById(id);
    }

    @Operation(
            summary = "Busca usuarios por nome",
            responses = @ApiResponse(
                    responseCode = "200",
                    description = "Usuarios encontrados",
                    content = @Content(
                            schema = @Schema(implementation = UserSearchResponseDTO.class),
                            examples = @ExampleObject(value = "{\"data\":[{\"id\":\"11111111-1111-1111-1111-111111111111\",\"name\":\"Rose Dias\",\"email\":\"rose@example.com\"}],\"total\":1}")
                    )
            )
    )
    @GetMapping(params = "name")
    public UserSearchResponseDTO findByName(@Parameter(example = "Rose") @RequestParam String name) {
        return service.findByName(name);
    }

    @Operation(
            summary = "Atualiza usuario",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = UpdateUserRequest.class),
                            examples = @ExampleObject(value = "{\"name\":\"Rose Dias\",\"login\":\"rosedias\",\"address\":\"Rua Central\"}")
                    )
            ),
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Usuario atualizado",
                            content = @Content(
                                    schema = @Schema(implementation = UserResponseDTO.class),
                                    examples = @ExampleObject(value = "{\"id\":\"11111111-1111-1111-1111-111111111111\",\"name\":\"Rose Dias\",\"email\":\"rose@example.com\",\"login\":\"rosedias\",\"address\":\"Rua Central\",\"userType\":\"CUSTOMER\",\"lastModifiedAt\":\"2026-05-05T10:00:00\"}")
                            )
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Usuario nao encontrado",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))
                    )
            }
    )
    @PutMapping("/{id}")
    public UserResponseDTO update(@Parameter(example = "11111111-1111-1111-1111-111111111111") @PathVariable UUID id,
                                  @RequestBody @Valid UpdateUserRequest request) {
        return service.updateUser(id, request);
    }

    @Operation(
            summary = "Altera a propria senha",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = ChangePasswordRequest.class),
                            examples = @ExampleObject(value = "{\"currentPassword\":\"Current@123\",\"newPassword\":\"Better@456\"}")
                    )
            ),
            responses = {
                    @ApiResponse(responseCode = "204", description = "Senha alterada"),
                    @ApiResponse(
                            responseCode = "401",
                            description = "Nao autenticado",
                            content = @Content(
                                    schema = @Schema(implementation = ProblemDetail.class),
                                    examples = @ExampleObject(value = "{\"type\":\"about:blank\",\"title\":\"Nao autorizado\",\"status\":401,\"detail\":\"Authentication is required\"}")
                            )
                    )
            }
    )
    @PatchMapping("/me/password")
    public ResponseEntity<Void> changeMyPassword(@RequestBody @Valid ChangePasswordRequest request, Principal principal) {
        service.changeMyPassword(extractAuthenticatedUserId(principal), request);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Remove usuario",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Usuario removido"),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Usuario nao encontrado",
                            content = @Content(schema = @Schema(implementation = ProblemDetail.class))
                    )
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(example = "11111111-1111-1111-1111-111111111111") @PathVariable UUID id) {
        service.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    private UUID extractAuthenticatedUserId(Principal principal) {
        if (principal == null || principal.getName() == null || principal.getName().isBlank()) {
            throw new UnauthorizedException("Authentication is required");
        }

        try {
            return UUID.fromString(principal.getName());
        } catch (IllegalArgumentException ex) {
            throw new UnauthorizedException("Invalid authenticated user");
        }
    }
}
