package NP_FYP.EquipSync.team.controller;

import NP_FYP.EquipSync.team.DTO.*;
import NP_FYP.EquipSync.team.service.TeamService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/team")
@RequiredArgsConstructor
@Validated
public class TeamController {

    private final TeamService teamService;


    @GetMapping("/getAllTeams")
    public ResponseEntity<List<TeamResponseDTO>> getAllTeam() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(this.teamService.getAllTeam());
    }

    // get all the team for the current logged-in user
    @GetMapping("/getYourTeam")
    public ResponseEntity<List<TeamResponseDTO>> getYourTeam(Authentication principal) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(this.teamService.getYourTeam(principal.getName()));
    }

    @PostMapping
    @PreAuthorize("hasRole('ENGINEER')")
    public ResponseEntity<TeamActionResponseDTO> createTeam (
            Authentication principal,
            @Valid @RequestBody TeamRequestDTO requestDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(this.teamService.createNewTeam(principal.getName(), requestDTO));
    }

    @PostMapping("/{teamId}/member")
    @PreAuthorize("hasRole('ENGINEER')")
    public ResponseEntity<TeamMemberActionResponseDTO> addTeamMember (
            @PathVariable @Positive(message = "teamId must be positive") Long teamId,
            @Valid  @RequestBody TeamMemberRequestDTO requestDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(this.teamService.addMemberToTeam(teamId, requestDTO.userId()));
    }


    @DeleteMapping("/{teamId}/member")
    @PreAuthorize("hasRole('ENGINEER')")
    public ResponseEntity<TeamMemberActionResponseDTO> removeTeamMember (
            @PathVariable @Positive(message = "teamId must be positive") Long teamId,
            @Valid  @RequestBody TeamMemberRequestDTO requestDTO) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(this.teamService.removeMemberFromTeam(teamId, requestDTO.userId()));
    }
}
