package NP_FYP.EquipSync.team.DTO;

import lombok.Builder;

import java.util.List;

@Builder
public record TeamMemberActionResponseDTO(
        TeamMemberRosterDTO teamMember,
        String message
) {
}
