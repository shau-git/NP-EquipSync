package NP_FYP.EquipSync.user.controller;

import NP_FYP.EquipSync.Role.DTO.RoleRequestDTO;
import NP_FYP.EquipSync.user.DTO.UserResponseDTO;
import NP_FYP.EquipSync.user.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Validated
public class UserController implements UserControllerInterface{
    private final UserService userService;

    @Override
    //@GetMapping("/currentUser")
    public ResponseEntity<UserResponseDTO> getCurrentUser(Authentication principal) {
        // principal.getName() is to get the 1st param (email) of UsernamePasswordAuthenticationToken
        // refer to JwtAuthenticationFilter.java // 4. Create authentication token
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(userService.getCurrentUser(principal.getName()));
    }

    @Override
    //@GetMapping("/allUser")
    public ResponseEntity<List<UserResponseDTO>> findAllUser() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(userService.findAll());
    }

    @Override
    // assign new role
    //@PostMapping("/{userId}/roles")
    //@PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> addRole(
            @PathVariable @Positive(message = "userId must be positive") Long userId,
            @Valid @RequestBody RoleRequestDTO roleRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userService.addRole(userId,roleRequestDTO.name().toUpperCase()));
    }

    @Override
    // Remove a role
    //@DeleteMapping("/{userId}/roles")
    //@PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> removeRole(
            @PathVariable @Positive(message = "userId must be positive") Long userId,
            @Valid @RequestBody RoleRequestDTO roleRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(userService.removeRole(userId,roleRequestDTO.name().toUpperCase()));
    }
}
