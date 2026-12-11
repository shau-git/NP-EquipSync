package NP_FYP.EquipSync.team.service;

import NP_FYP.EquipSync.common.exception.BusinessException;
import NP_FYP.EquipSync.common.exception.ErrorCode;
import NP_FYP.EquipSync.team.DTO.TeamActionResponseDTO;
import NP_FYP.EquipSync.team.DTO.TeamMemberActionResponseDTO;
import NP_FYP.EquipSync.team.DTO.TeamRequestDTO;
import NP_FYP.EquipSync.team.DTO.TeamResponseDTO;
import NP_FYP.EquipSync.team.Team;
import NP_FYP.EquipSync.team.TeamMember;
import NP_FYP.EquipSync.team.mapper.TeamMapper;
import NP_FYP.EquipSync.team.repo.TeamMemberRepository;
import NP_FYP.EquipSync.team.repo.TeamRepository;
import NP_FYP.EquipSync.user.User;
import NP_FYP.EquipSync.user.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepo;
    private final TeamMemberRepository teamMemberRepo;
    private final TeamMapper teamMapper;
    private final UserService userService;




    public List<TeamResponseDTO> getAllTeam() {
        List<Team> allTeam = this.teamRepo.findAll(Sort.by(Sort.Direction.ASC, "name"));
        return allTeam.stream()
                .map(team -> this.teamMapper.from_Team_ListTeamMember_to_TeamResponseDTO(team, team.getMembers().stream().toList()))
                .toList();
    }



    public List<TeamResponseDTO> getYourTeam(String email) {
        User currentUser = this.userService.getByEmail(email);
        List<Team> yourTeam = this.teamRepo.findActiveTeamsByUserId(currentUser.getUserId());
        return yourTeam.stream()
                .map(team -> this.teamMapper.from_Team_ListTeamMember_to_TeamResponseDTO(team, team.getMembers().stream().toList()))
                .toList();
    }




    @Transactional
    public TeamActionResponseDTO createNewTeam(String userEmail, TeamRequestDTO requestDTO) {

        String teamName = requestDTO.name();

        // check is the team name used
        if (this.teamRepo.findByName(teamName).isPresent()) {
            throw new BusinessException(ErrorCode.TEAM_NAME_ALREADY_EXISTS, teamName);
        }

        // register the new team name
        Team newTeam = Team.builder()
                .name(teamName)
                .build();

        Team saved = this.teamRepo.save(newTeam);

        // get the user info
        User user = this.userService.getByEmail(userEmail);

        // add the user to the team
        TeamMember owner = this.syncNewTeamMember(saved, user);

        return this.teamMapper.toTeamActionResponseDTO(saved, List.of(owner), teamName + " created!");
    }





    @Transactional // Runs the entire method inside a single database transaction so changes commit or roll back together
    public TeamMemberActionResponseDTO addMemberToTeam(long teamId, Long userId) {
        Team team = this.findTeamById(teamId); // Fetch the target team or throw TEAM_ID_NOT_FOUND if it doesn't exist
        User user = this.userService.findUserById(userId); // Fetch the target user or throw if the user doesn't exist

        this.teamMemberRepo.findMember(teamId, userId).ifPresentOrElse( // Look up an existing TeamMember row for this (teamId, userId) pair
                existing -> { // Runs when a membership record already exists in the database
                    if (!existing.isRemoved()) { // Check if the user is already an active member of the team
                        throw new BusinessException( // Reject duplicate active membership
                                ErrorCode.TEAM_MEMBER_ALREADY_EXISTS,
                                user.getEmail(), userId, team.getName(), teamId
                        );
                    }
                    existing.setRemoved(false); // Re-activate the previously removed membership record
                    this.teamMemberRepo.save(existing); // Persist the updated removed=false state
                },
                () -> this.syncNewTeamMember(team, user) // Runs when no membership row exists yet; creates, links, and saves a new TeamMember
        );

        return this.buildActiveMemberResponse(team, "Member added to team successfully"); // Map active members to the action response DTO
    }



    @Transactional // Runs the removal flow atomically within one transaction
    public TeamMemberActionResponseDTO removeMemberFromTeam(long teamId, Long userId) {
        Team team = this.findTeamById(teamId); // Fetch the target team or throw TEAM_ID_NOT_FOUND if it doesn't exist
        User user = this.userService.findUserById(userId); // Fetch the target user or throw if the user doesn't exist

        TeamMember targetTeamMember = this.teamMemberRepo.findMember(teamId, userId) // Look up the membership row for this (teamId, userId) pair
                .orElseThrow(() -> new BusinessException( // Throw if no membership record exists at all
                        ErrorCode.TEAM_MEMBER_NOT_EXISTS, user.getEmail(), userId, team.getName()
                ));

        if (targetTeamMember.isRemoved()) { // Check if the member was already marked as removed earlier
            throw new BusinessException( // Reject removing a member who is already removed
                    ErrorCode.TEAM_MEMBER_NOT_EXISTS, user.getEmail(), userId, team.getName()
            );
        }

        targetTeamMember.setRemoved(true); // Soft-delete the membership by marking removed as true
        this.teamMemberRepo.save(targetTeamMember); // Persist the updated removed=true state

        return this.buildActiveMemberResponse(team, "Member removed from team successfully"); // Map remaining active members to the response DTO
    }




    // helper methods
    public Team findTeamById(Long teamId) {
        return this.teamRepo.findById(teamId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TEAM_ID_NOT_FOUND, teamId));
    }




    public TeamMember syncNewTeamMember(Team team, User user) {

        TeamMember newMember =  TeamMember.builder()
                .user(user)
                .removed(false)
                .build();

        // Create a new membership and sync both sides of the bidirectional relationship
        team.addMember(newMember);
        user.addTeamMember(newMember);
        return this.teamMemberRepo.save(newMember);
    }


    // Helper method to collect current active members and format them into the standard action DTO
    public TeamMemberActionResponseDTO buildActiveMemberResponse(Team team, String message) {
        List<TeamMember> updatedMembersList = team.getMembers().stream() // Streams the team's internal Set<TeamMember> collection
                .toList();                                         // Collects the matching active members into an unmodifiable List

        return this.teamMapper.toTeamMemberActionResponseDTO(updatedMembersList, message); // Maps the active list and status message into TeamMemberActionResponseDTO
    }
}
