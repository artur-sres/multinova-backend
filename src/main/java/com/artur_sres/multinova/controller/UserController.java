package com.artur_sres.multinova.controller;

import com.artur_sres.multinova.dto.user.UserRequestDTO;
import com.artur_sres.multinova.dto.user.UserPatchDTO;
import com.artur_sres.multinova.dto.user.UserResponseDTO;
import com.artur_sres.multinova.service.UserService;
import com.artur_sres.multinova.security.AuthenticatedUserProvider;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public UserController(UserService userService, AuthenticatedUserProvider authenticatedUserProvider) {
        this.userService = userService;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    public record ProfileName(@jakarta.validation.constraints.NotBlank(message = "Informe seu nome.")
                              @jakarta.validation.constraints.Size(max = 150, message = "O nome deve ter até 150 caracteres.") String name) {}

    @GetMapping("/me")
    public UserResponseDTO getMyProfile() {
        return userService.searchByID(authenticatedUserProvider.getCurrentUser().getId());
    }

    @PatchMapping("/me")
    public UserResponseDTO updateMyProfile(@Valid @RequestBody ProfileName profile) {
        UserPatchDTO dto = new UserPatchDTO();
        dto.setName(profile.name().trim());
        return userService.update(authenticatedUserProvider.getCurrentUser().getId(), dto);
    }

    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserRequestDTO dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.create(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserByID(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(userService.searchByID(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUserByID(@PathVariable Long id, @Valid @RequestBody UserPatchDTO dto) {
        return ResponseEntity.status(HttpStatus.OK).body(userService.update(id, dto));
    }
}
