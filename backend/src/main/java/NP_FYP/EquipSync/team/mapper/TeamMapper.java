package NP_FYP.EquipSync.team.mapper;


import NP_FYP.EquipSync.team.DTO.*;
import NP_FYP.EquipSync.team.Team;
import NP_FYP.EquipSync.team.TeamMember;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TeamMapper {



    public TeamActionResponseDTO toTeamActionResponseDTO(Team team, List<TeamMember> members, String message) {
        return TeamActionResponseDTO.builder()
                .team(from_Team_ListTeamMember_to_TeamResponseDTO(team, members))
                .message(message)
                .build();
    }




    public TeamMemberActionResponseDTO toTeamMemberActionResponseDTO(List<TeamMember> members, String message) {
        return TeamMemberActionResponseDTO.builder()
                .teamMember(from_ListTeamMember_to_TeamMemberRosterDTO(members))
                .message(message)
                .build();
    }



    public TeamResponseDTO from_Team_ListTeamMember_to_TeamResponseDTO(Team team, List<TeamMember> members) {
        return TeamResponseDTO.builder()
                .teamId(team.getTeamId())
                .name(team.getName())
                .createdDate(team.getCreatedDate())
                .lastModifiedDate(team.getLastModifiedDate())
                .createdBy(team.getCreatedBy())
                .lastModifiedBy(team.getLastModifiedBy())
                .teamMember(from_ListTeamMember_to_TeamMemberRosterDTO(members))
                .build();
    }



    public TeamMemberDTO from_TeamMember_to_TeamMemberResponseDTO(TeamMember member) {
        return TeamMemberDTO.builder()
                .userId(member.getUser().getUserId())
                .name(member.getUser().getName())
                .email(member.getUser().getEmail())
                .removed(member.isRemoved())
                .build();

    }




    public List<TeamMemberDTO> from_ListTeamMember_to_TeamMemberDTOList(List<TeamMember> members) {
        if (members == null) {
            return List.of();
        }
        return members.stream()
                .map(this::from_TeamMember_to_TeamMemberResponseDTO)
                .toList();
    }




    public TeamMemberRosterDTO from_ListTeamMember_to_TeamMemberRosterDTO(List<TeamMember> members) {
        // if member is null, create an empty list for both active & removed field
        if (members == null || members.isEmpty()) {
            return TeamMemberRosterDTO.builder()
                    .active(List.of())
                    .removed(List.of())
                    .build();
        }

        // active member list
        List<TeamMemberDTO> active = this.from_ListTeamMember_to_TeamMemberDTOList(
                members.stream()
                    .filter(member -> !member.isRemoved())
                    .toList()
        );

        // removed member list
        List<TeamMemberDTO> removed = this.from_ListTeamMember_to_TeamMemberDTOList(
                members.stream()
                    .filter(TeamMember::isRemoved)
                    .toList()
        );

        return TeamMemberRosterDTO.builder()
                .active(active)
                .removed(removed)
                .build();
    }
}
