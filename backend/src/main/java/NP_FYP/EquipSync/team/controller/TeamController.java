package NP_FYP.EquipSync.team.controller;

import NP_FYP.EquipSync.team.DTO.*;
import NP_FYP.EquipSync.team.service.TeamService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/team")
@RequiredArgsConstructor
@Validated
@Tag(name = "Team & TeamMember-Controller")
public class TeamController implements TeamControllerInterface{

    private final TeamService teamService;

    @Override
    public ResponseEntity<List<TeamResponseDTO>> getAllTeam() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(this.teamService.getAllTeam());
    }

    // get all the team for the current logged-in user
    @Override
    public ResponseEntity<List<TeamResponseDTO>> getYourTeam(Authentication principal) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(this.teamService.getYourTeam(principal.getName()));
    }

    @Override
    public ResponseEntity<TeamActionResponseDTO> createTeam (
            Authentication principal,
            TeamRequestDTO requestDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(this.teamService.createNewTeam(principal.getName(), requestDTO));
    }

    @Override
    public ResponseEntity<TeamMemberActionResponseDTO> addTeamMember (
            Long teamId,
            TeamMemberRequestDTO requestDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(this.teamService.addMemberToTeam(teamId, requestDTO.userId()));
    }


    @Override
    public ResponseEntity<TeamMemberActionResponseDTO> removeTeamMember (
            Long teamId,
            TeamMemberRequestDTO requestDTO) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(this.teamService.removeMemberFromTeam(teamId, requestDTO.userId()));
    }
}
