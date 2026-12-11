package NP_FYP.EquipSync.team.DTO;

import lombok.Builder;

@Builder
public record TeamMemberDTO(
        Long userId,
        String name,
        String email,
        boolean removed
) {
}
