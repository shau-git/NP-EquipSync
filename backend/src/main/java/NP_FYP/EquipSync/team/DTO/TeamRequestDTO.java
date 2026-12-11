package NP_FYP.EquipSync.team.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record TeamRequestDTO(
        @NotBlank(message = "Team name is required")
        String name
) {
}
