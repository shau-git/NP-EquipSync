package NP_FYP.EquipSync.team.DTO;

import lombok.Builder;

@Builder
public record TeamActionResponseDTO(
        TeamResponseDTO team,
        String message
) {
}
