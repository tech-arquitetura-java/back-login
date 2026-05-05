package com.inpro.users.controller.v1;

import com.inpro.users.domain.exception.UnauthorizedException;
import com.inpro.users.dto.v1.request.ChangePasswordRequest;
import com.inpro.users.dto.v1.request.UpdateUserRequest;
import com.inpro.users.dto.v1.request.UserRequestDTO;
import com.inpro.users.dto.v1.response.UserSearchResponseDTO;
import com.inpro.users.dto.v1.response.UserResponseDTO;
import com.inpro.users.service.v1.UserService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @PostMapping
    public UserResponseDTO create(@RequestBody @Valid UserRequestDTO request) {
        return service.createUser(request);
    }

    @GetMapping("/{id}")
    public UserResponseDTO findById(@PathVariable UUID id) {
        return service.findById(id);
    }

    @GetMapping(params = "name")
    public UserSearchResponseDTO findByName(@RequestParam String name) {
        return service.findByName(name);
    }

    @PutMapping("/{id}")
    public UserResponseDTO update(@PathVariable UUID id, @RequestBody @Valid UpdateUserRequest request) {
        return service.updateUser(id, request);
    }

    @PatchMapping("/me/password")
    public ResponseEntity<Void> changeMyPassword(@RequestBody @Valid ChangePasswordRequest request, Principal principal) {
        service.changeMyPassword(extractAuthenticatedUserId(principal), request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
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
