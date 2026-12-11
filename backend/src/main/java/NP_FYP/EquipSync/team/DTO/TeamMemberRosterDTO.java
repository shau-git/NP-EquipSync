package NP_FYP.EquipSync.team.DTO;

import lombok.Builder;

import java.util.List;

@Builder
public record TeamMemberRosterDTO(
        List<TeamMemberDTO> active,
        List<TeamMemberDTO> removed
) {
}
