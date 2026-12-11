package NP_FYP.EquipSync.team.DTO;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TeamMemberRequestDTO(
        @Positive(message = "userId must be positive")
        @NotNull(message = "userId is required")
        Long userId
) {
}
