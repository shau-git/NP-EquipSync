package NP_FYP.EquipSync.team.DTO;

import lombok.Builder;

import java.time.LocalDate;

@Builder
public record TeamResponseDTO(
        Long teamId,
        String name,
        LocalDate createdDate,
        LocalDate lastModifiedDate,
        String createdBy,
        String lastModifiedBy,
        TeamMemberRosterDTO teamMember
) {
}
