package NP_FYP.EquipSync.Role.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;


public record RoleRequestDTO(
        @NotBlank(message = "Role is required")
        @Pattern(
                regexp = "^(ROLE_ADMIN|ROLE_OPERATOR|ROLE_ENGINEER|ROLE_OVEN_MANAGER)$",
                flags = Pattern.Flag.CASE_INSENSITIVE,
                message = "Invalid role. Allowed roles are: ROLE_ADMIN, ROLE_OPERATOR, ROLE_ENGINEER, ROLE_OVEN_MANAGER"
        )
        String name
) {
}
