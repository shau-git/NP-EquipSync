package NP_FYP.EquipSync.team.unit;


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
import NP_FYP.EquipSync.team.service.TeamService;
import NP_FYP.EquipSync.user.User;
import NP_FYP.EquipSync.user.service.UserService;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;
import java.util.Optional;

import static NP_FYP.EquipSync.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class TeamServiceTest {

    @Spy
    @InjectMocks
    private TeamService teamServiceTest;

    @Mock
    private UserService userServiceTest;

    @Mock
    private TeamRepository teamRepoTest;

    @Mock
    private TeamMemberRepository teamMemberRepoTest;

    @Spy
    private final TeamMapper teamMapperTest = new TeamMapper();


    // ************************************ getAllTeam ************************************
    @Nested
    class GetAllTeam {
        @Test
        void getAllTeam_should_return_all_teams_sorted_by_name_as_dto_list() {
            // --- given ---
            User User_1 = user(101L, "Johnny Joestar", "jojo@gmail.com");
            User User_2 = user(102L, "Gyro Zeppeli", "gyro@gmail.com");

            Team Team_A = team(10L,"Team A", User_1.getEmail());
            Team_A.addMember(member(1L, User_1, Team_A, false));

            Team Team_B = team(11L, "Team B", User_2.getEmail());
            Team_B.addMember(member(1L, User_2, Team_B, false));

            List<Team> teamsFromRepo = List.of(Team_A, Team_B);

            given(teamRepoTest.findAll(Sort.by(Sort.Direction.ASC, "name")))
                    .willReturn(teamsFromRepo);

            // --- when ---
            List<TeamResponseDTO> result = teamServiceTest.getAllTeam();

            // --- then ---
            assertNotNull(result);
            assertAll("All teams DTO list",
                    () -> assertEquals(2, result.size()),
                    () -> assertEquals("Team A", result.get(0).name()),
                    () -> assertEquals("Team B", result.get(1).name()),
                    () -> assertEquals(1, result.get(0).teamMember().active().size()),
                    () -> assertEquals("jojo@gmail.com", result.get(0).teamMember().active().get(0).email())
            );

            verify(teamRepoTest, times(1)).findAll(Sort.by(Sort.Direction.ASC, "name"));
            verify(teamMapperTest, times(2)).from_Team_ListTeamMember_to_TeamResponseDTO(any(Team.class), anyList());
        }


        @Test
        void getAllTeam_should_return_empty_list_when_no_teams_exist() {
            // --- given ---
            given(teamRepoTest.findAll(Sort.by(Sort.Direction.ASC, "name")))
                    .willReturn(List.of());

            // --- when ---
            List<TeamResponseDTO> result = teamServiceTest.getAllTeam();

            // --- then ---
            assertNotNull(result);
            assertTrue(result.isEmpty());
            verify(teamRepoTest, times(1)).findAll(Sort.by(Sort.Direction.ASC, "name"));
            verify(teamMapperTest, never()).from_Team_ListTeamMember_to_TeamResponseDTO(any(Team.class), anyList());
        }

    }



    // ************************************ getYourTeam ************************************
    @Nested
    class GetYourTeam{

        @Test
        void getYourTeam_should_return_active_teams_for_user_email() {
            // --- given ---
            String email = "jojo@gmail.com";
            User user_1 = user(1L,"Johnny Joestar", email);
            User user_2 = user(2L, "Gyro Zeppeli", "gyro@gmail.com");

            Team Team_A = team(10L, "Team A", user_1.getEmail());
            Team_A.addMember(member(100L, user_1, Team_A, false));
            Team_A.addMember(member(101L,user_2, Team_A, false));

            Team Team_B = team(20L,"Team B", user_2.getEmail());
            Team_B.addMember(member( 102L, user_1, Team_B, false));

            given(userServiceTest.getByEmail(email))
                    .willReturn(user_1);

            given(teamRepoTest.findActiveTeamsByUserId(user_1.getUserId()))
                    .willReturn(List.of(Team_A, Team_B));

            // --- when ---
            List<TeamResponseDTO> result = teamServiceTest.getYourTeam(email);

            // --- then ---
            assertNotNull(result);
            assertAll("User active teams DTO list",
                    () -> assertEquals(2, result.size()),
                    () -> assertEquals("Team A", result.get(0).name()),
                    () -> assertEquals(2, result.get(0).teamMember().active().size()),
                    () -> assertEquals("Team B", result.get(1).name()),
                    () -> assertEquals(1, result.get(1).teamMember().active().size())
            );

            verify(userServiceTest, times(1)).getByEmail(email);
            verify(teamRepoTest, times(1)).findActiveTeamsByUserId(user_1.getUserId());
            verify(teamMapperTest, times(2)).from_Team_ListTeamMember_to_TeamResponseDTO(any(Team.class), anyList());
        }


        @Test
        void getYourTeam_should_return_empty_list_when_user_has_no_active_teams() {
            // --- given ---
            String email = "jojo@gmail.com";
            User user = user(1L, "Johnny Joestar", email);

            given(userServiceTest.getByEmail(email))
                    .willReturn(user);

            given(teamRepoTest.findActiveTeamsByUserId(user.getUserId()))
                    .willReturn(List.of());

            // --- when ---
            List<TeamResponseDTO> result = teamServiceTest.getYourTeam(email);

            // --- then ---
            assertNotNull(result);
            assertTrue(result.isEmpty());

            verify(userServiceTest, times(1)).getByEmail(email);
            verify(teamRepoTest, times(1)).findActiveTeamsByUserId(user.getUserId());
            verify(teamMapperTest, never()).from_Team_ListTeamMember_to_TeamResponseDTO(any(Team.class), anyList());
        }


        @Test
        void getYourTeam_should_propagate_exception_when_user_not_found() {
            // --- given ---
            String nonExistentEmail = "unknown@gmail.com";

            given(userServiceTest.getByEmail(nonExistentEmail))
                    .willThrow(new UsernameNotFoundException("User not found: " + nonExistentEmail));

            // --- when & then ---
            assertThrows(
                    UsernameNotFoundException.class,
                    () -> teamServiceTest.getYourTeam(nonExistentEmail)
            );

            verify(userServiceTest, times(1)).getByEmail(nonExistentEmail);
            verify(teamRepoTest, never()).findActiveTeamsByUserId(any());
            verify(teamMapperTest, never()).from_Team_ListTeamMember_to_TeamResponseDTO(any(Team.class), anyList());
        }
    }



    // ************************************ createNewTeam ************************************
    @Nested
    class CreateNewTeam{

        @Test
        void createNewTeam_should_create_team_add_creator_as_active_member_and_return_action_dto() {
            // --- given ---
            String userEmail = "jojo@gmail.com";
            String teamName = "Team A";
            TeamRequestDTO requestDTO = teamRequestDTO(teamName);

            User creator = user(10L, "Johnny Joestar", userEmail);
            String expectedMessage = teamName + " created!";

            given(teamRepoTest.findByName(teamName))
                    .willReturn(Optional.empty());

            given(teamRepoTest.save(any(Team.class)))
                    .willAnswer(inv -> inv.getArgument(0));

            given(userServiceTest.getByEmail(userEmail))
                    .willReturn(creator);

            given(teamMemberRepoTest.save(any(TeamMember.class)))
                    .willAnswer(inv -> inv.getArgument(0));

            // --- when ---
            TeamActionResponseDTO actualResponse = teamServiceTest.createNewTeam(userEmail, requestDTO);

            // --- then ---
            assertNotNull(actualResponse);
            assertAll("Created team action response",
                    () -> assertEquals(expectedMessage, actualResponse.message()),
                    () -> assertEquals(teamName, actualResponse.team().name()),
                    () -> assertEquals(1, actualResponse.team().teamMember().active().size()),
                    () -> assertEquals(userEmail, actualResponse.team().teamMember().active().get(0).email()),
                    () -> assertFalse(actualResponse.team().teamMember().active().get(0).removed())
            );

            verify(teamRepoTest, times(1)).findByName(teamName);
            verify(teamRepoTest, times(1)).save(any(Team.class));
            verify(userServiceTest, times(1)).getByEmail(userEmail);
            // When using any matcher (like any(Team.class)), all other arguments must also be
            // matchers—wrap raw values like `creator` in eq(...) instead of passing them bare.
            verify(teamServiceTest, times(1)).syncNewTeamMember(any(Team.class), eq(creator));
            verify(teamMemberRepoTest, times(1)).save(any(TeamMember.class));
            verify(teamMapperTest, times(1)).toTeamActionResponseDTO(any(Team.class), anyList(), eq(expectedMessage));
        }

        @Test
        void createNewTeam_should_throw_BusinessException_when_team_name_already_exists() {
            // --- given ---
            String userEmail = "jojo@gmail.com";
            String duplicateName = "Team A";
            TeamRequestDTO requestDTO = teamRequestDTO(duplicateName);
            Team existingTeam = team(10L, duplicateName, userEmail);

            given(teamRepoTest.findByName(duplicateName))
                    .willReturn(Optional.of(existingTeam));

            // --- when & then ---
            BusinessException exception = assertThrows(
                    BusinessException.class,
                    () -> teamServiceTest.createNewTeam(userEmail, requestDTO)
            );

            assertAll("Duplicate team name exception",
                    () -> assertEquals(ErrorCode.TEAM_NAME_ALREADY_EXISTS, exception.getErrorCode()),
                    () -> assertTrue(exception.getMessage().contains(duplicateName))
            );

            verify(teamRepoTest, times(1)).findByName(duplicateName);
            verify(teamRepoTest, never()).save(any(Team.class));
            verify(userServiceTest, never()).getByEmail(anyString());
            // Use matchers for all arguments (e.g., any(), any()) so Mockito doesn't mix raw
            // values and argument matchers on the same verification call.
            verify(teamServiceTest, never()).syncNewTeamMember(any(), any());
            verify(teamMemberRepoTest, never()).save(any(TeamMember.class));
            verify(teamMapperTest, never()).toTeamActionResponseDTO(any(), any(), any());
        }
    }


    // ************************************ addMemberToTeam ************************************
    @Nested
    class AddMemberToTeam {
        @Test
        void addMemberToTeam_should_add_new_member_and_return_action_dto_when_no_membership_exists() {
            // --- given ---
            long teamId = 10L;
            Long newUserId = 102L;
            String expectedMessage = "Member added to team successfully";

            User existingMemberUser = user(101L, "Johnny Joestar", "jojo@gmail.com");
            User newUser = user(newUserId, "Gyro Zeppeli", "gyro@gmail.com");
            Team targetTeam = team(teamId, "Team A", existingMemberUser.getEmail());
            targetTeam.addMember(member(1L, existingMemberUser, targetTeam, false));

            given(teamRepoTest.findById(teamId))
                    .willReturn(Optional.of(targetTeam));

            given(userServiceTest.findUserById(newUserId))
                    .willReturn(newUser);

            given(teamMemberRepoTest.findMember(teamId, newUserId))
                    .willReturn(Optional.empty());

            given(teamMemberRepoTest.save(any(TeamMember.class)))
                    .willAnswer(inv -> inv.getArgument(0));

            // --- when ---
            TeamMemberActionResponseDTO actualResponse = teamServiceTest.addMemberToTeam(teamId, newUserId);

            // --- then ---
            assertNotNull(actualResponse);
            assertAll("Added new team member response",
                    () -> assertEquals(expectedMessage, actualResponse.message()),
                    () -> assertEquals(2, actualResponse.teamMember().active().size()),
                    () -> assertEquals(0, actualResponse.teamMember().removed().size()),
                    () -> assertTrue(newUser.getTeamMembers().stream()
                            .anyMatch(m -> m.getTeam().equals(targetTeam) && !m.isRemoved()))
            );

            verify(teamRepoTest, times(1)).findById(teamId);
            verify(userServiceTest, times(1)).findUserById(newUserId);
            verify(teamMemberRepoTest, times(1)).findMember(teamId, newUserId);
            verify(teamMemberRepoTest, times(1)).save(any(TeamMember.class));
            verify(teamMapperTest, times(1)).toTeamMemberActionResponseDTO(anyList(), eq(expectedMessage));
        }

        @Test
        void addMemberToTeam_should_reactivate_member_and_return_action_dto_when_previously_removed() {
            // --- given ---
            long teamId = 10L;
            Long targetUserId = 102L;
            String expectedMessage = "Member added to team successfully";

            User ownerUser = user(101L, "Johnny Joestar", "jojo@gmail.com");
            User removedUser = user(targetUserId, "Gyro Zeppeli", "gyro@gmail.com");
            Team targetTeam = team(teamId, "Team A", ownerUser.getEmail());
            TeamMember removedMembership = member(2L, removedUser, targetTeam, true);
            targetTeam.addMember(removedMembership);

            given(teamRepoTest.findById(teamId))
                    .willReturn(Optional.of(targetTeam));

            given(userServiceTest.findUserById(targetUserId))
                    .willReturn(removedUser);

            given(teamMemberRepoTest.findMember(teamId, targetUserId))
                    .willReturn(Optional.of(removedMembership));

            given(teamMemberRepoTest.save(removedMembership))
                    .willReturn(removedMembership);

            // --- when ---
            TeamMemberActionResponseDTO actualResponse = teamServiceTest.addMemberToTeam(teamId, targetUserId);

            // --- then ---
            assertNotNull(actualResponse);
            assertAll("Reactivated team member response",
                    () -> assertEquals(expectedMessage, actualResponse.message()),
                    () -> assertFalse(removedMembership.isRemoved()),
                    () -> assertEquals(1, actualResponse.teamMember().active().size())
            );

            verify(teamRepoTest, times(1)).findById(teamId);
            verify(userServiceTest, times(1)).findUserById(targetUserId);
            verify(teamMemberRepoTest, times(1)).findMember(teamId, targetUserId);
            verify(teamMemberRepoTest, times(1)).save(removedMembership);
            verify(teamMapperTest, times(1)).toTeamMemberActionResponseDTO(anyList(), eq(expectedMessage));
        }

        @Test
        void addMemberToTeam_should_throw_BusinessException_when_user_is_already_active_member() {
            // --- given ---
            long teamId = 10L;
            Long existingUserId = 101L;

            User activeUser = user(existingUserId, "Johnny Joestar", "jojo@gmail.com");
            Team targetTeam = team(teamId, "Team A", activeUser.getEmail());
            TeamMember activeMembership = member(1L, activeUser, targetTeam, false);
            targetTeam.addMember(activeMembership);

            given(teamRepoTest.findById(teamId))
                    .willReturn(Optional.of(targetTeam));

            given(userServiceTest.findUserById(existingUserId))
                    .willReturn(activeUser);

            given(teamMemberRepoTest.findMember(teamId, existingUserId))
                    .willReturn(Optional.of(activeMembership));

            // --- when & then ---
            BusinessException exception = assertThrows(
                    BusinessException.class,
                    () -> teamServiceTest.addMemberToTeam(teamId, existingUserId)
            );

            assertEquals(ErrorCode.TEAM_MEMBER_ALREADY_EXISTS, exception.getErrorCode());

            verify(teamRepoTest, times(1)).findById(teamId);
            verify(userServiceTest, times(1)).findUserById(existingUserId);
            verify(teamMemberRepoTest, times(1)).findMember(teamId, existingUserId);
            verify(teamMemberRepoTest, never()).save(any());
            verify(teamMapperTest, never()).toTeamMemberActionResponseDTO(any(), any());
        }

        @Test
        void addMemberToTeam_should_throw_BusinessException_when_team_not_found() {
            // --- given ---
            long missingTeamId = 999L;
            Long userId = 101L;

            given(teamRepoTest.findById(missingTeamId))
                    .willReturn(Optional.empty());

            // --- when & then ---
            BusinessException exception = assertThrows(
                    BusinessException.class,
                    () -> teamServiceTest.addMemberToTeam(missingTeamId, userId)
            );

            assertEquals(ErrorCode.TEAM_ID_NOT_FOUND, exception.getErrorCode());

            verify(teamRepoTest, times(1)).findById(missingTeamId);
            verifyNoInteractions(userServiceTest, teamMemberRepoTest, teamMapperTest);
        }

        @Test
        void addMemberToTeam_should_propagate_exception_when_user_not_found() {
            // --- given ---
            long teamId = 10L;
            Long missingUserId = 999L;
            Team targetTeam = team(teamId, "Team A", "jojo@gmail.com");

            given(teamRepoTest.findById(teamId))
                    .willReturn(Optional.of(targetTeam));

            given(userServiceTest.findUserById(missingUserId))
                    .willThrow(new UsernameNotFoundException("User not found: " + missingUserId));

            // --- when & then ---
            assertThrows(
                    UsernameNotFoundException.class,
                    () -> teamServiceTest.addMemberToTeam(teamId, missingUserId)
            );

            verify(teamRepoTest, times(1)).findById(teamId);
            verify(userServiceTest, times(1)).findUserById(missingUserId);
            verifyNoInteractions(teamMemberRepoTest, teamMapperTest);
        }
    }


    // ************************************ removeMemberFromTeam ************************************
    @Nested
    class RemoveMemberFromTeam {
        @Test
        void removeMemberFromTeam_should_soft_delete_member_and_return_action_dto_when_active_member_exists() {
            // --- given ---
            long teamId = 10L;
            Long targetUserId = 102L;
            String expectedMessage = "Member removed from team successfully";

            User ownerUser = user(101L, "Johnny Joestar", "jojo@gmail.com");
            User targetUser = user(targetUserId, "Gyro Zeppeli", "gyro@gmail.com");
            Team targetTeam = team(teamId, "Team A", ownerUser.getEmail());

            TeamMember ownerMembership = member(1L, ownerUser, targetTeam, false);
            TeamMember targetMembership = member(2L, targetUser, targetTeam, false);
            targetTeam.addMember(ownerMembership);
            targetTeam.addMember(targetMembership);

            given(teamRepoTest.findById(teamId))
                    .willReturn(Optional.of(targetTeam));

            given(userServiceTest.findUserById(targetUserId))
                    .willReturn(targetUser);

            given(teamMemberRepoTest.findMember(teamId, targetUserId))
                    .willReturn(Optional.of(targetMembership));

            given(teamMemberRepoTest.save(targetMembership))
                    .willReturn(targetMembership);

            // --- when ---
            TeamMemberActionResponseDTO actualResponse = teamServiceTest.removeMemberFromTeam(teamId, targetUserId);

            // --- then ---
            assertNotNull(actualResponse);
            assertAll("Removed team member response",
                    () -> assertEquals(expectedMessage, actualResponse.message()),
                    () -> assertTrue(targetMembership.isRemoved()),
                    () -> assertEquals(1, actualResponse.teamMember().removed().size()),
                    () -> assertEquals(1, actualResponse.teamMember().active().size())
            );

            verify(teamRepoTest, times(1)).findById(teamId);
            verify(userServiceTest, times(1)).findUserById(targetUserId);
            verify(teamMemberRepoTest, times(1)).findMember(teamId, targetUserId);
            verify(teamMemberRepoTest, times(1)).save(targetMembership);
            verify(teamMapperTest, times(1)).toTeamMemberActionResponseDTO(anyList(), eq(expectedMessage));
        }

        @Test
        void removeMemberFromTeam_should_throw_BusinessException_when_membership_does_not_exist() {
            // --- given ---
            long teamId = 10L;
            Long targetUserId = 102L;

            User ownerUser = user(101L, "Johnny Joestar", "jojo@gmail.com");
            User nonMemberUser = user(targetUserId, "Gyro Zeppeli", "gyro@gmail.com");
            Team targetTeam = team(teamId, "Team A", ownerUser.getEmail());

            given(teamRepoTest.findById(teamId))
                    .willReturn(Optional.of(targetTeam));

            given(userServiceTest.findUserById(targetUserId))
                    .willReturn(nonMemberUser);

            given(teamMemberRepoTest.findMember(teamId, targetUserId))
                    .willReturn(Optional.empty());

            // --- when & then ---
            BusinessException exception = assertThrows(
                    BusinessException.class,
                    () -> teamServiceTest.removeMemberFromTeam(teamId, targetUserId)
            );

            assertAll("Missing membership exception",
                    () -> assertEquals(ErrorCode.TEAM_MEMBER_NOT_EXISTS, exception.getErrorCode()),
                    () -> assertTrue(exception.getMessage().contains(nonMemberUser.getEmail())),
                    () -> assertTrue(exception.getMessage().contains(targetTeam.getName()))
            );

            verify(teamRepoTest, times(1)).findById(teamId);
            verify(userServiceTest, times(1)).findUserById(targetUserId);
            verify(teamMemberRepoTest, times(1)).findMember(teamId, targetUserId);
            verify(teamMemberRepoTest, never()).save(any());
            verify(teamMapperTest, never()).toTeamMemberActionResponseDTO(any(), any());
        }


        @Test
        void removeMemberFromTeam_should_throw_BusinessException_when_member_is_already_removed() {
            // --- given ---
            long teamId = 10L;
            Long targetUserId = 102L;

            User ownerUser = user(101L, "Johnny Joestar", "jojo@gmail.com");
            User removedUser = user(targetUserId, "Gyro Zeppeli", "gyro@gmail.com");
            Team targetTeam = team(teamId, "Team A", ownerUser.getEmail());
            TeamMember alreadyRemovedMembership = member(2L, removedUser, targetTeam, true);
            targetTeam.addMember(alreadyRemovedMembership);

            given(teamRepoTest.findById(teamId))
                    .willReturn(Optional.of(targetTeam));

            given(userServiceTest.findUserById(targetUserId))
                    .willReturn(removedUser);

            given(teamMemberRepoTest.findMember(teamId, targetUserId))
                    .willReturn(Optional.of(alreadyRemovedMembership));

            // --- when & then ---
            BusinessException exception = assertThrows(
                    BusinessException.class,
                    () -> teamServiceTest.removeMemberFromTeam(teamId, targetUserId)
            );

            assertAll("Already removed member exception",
                    () -> assertEquals(ErrorCode.TEAM_MEMBER_NOT_EXISTS, exception.getErrorCode()),
                    () -> assertTrue(exception.getMessage().contains(removedUser.getEmail())),
                    () -> assertTrue(exception.getMessage().contains(targetTeam.getName()))
            );

            verify(teamRepoTest, times(1)).findById(teamId);
            verify(userServiceTest, times(1)).findUserById(targetUserId);
            verify(teamMemberRepoTest, times(1)).findMember(teamId, targetUserId);
            verify(teamMemberRepoTest, never()).save(any());
            verify(teamMapperTest, never()).toTeamMemberActionResponseDTO(any(), any());
        }

        @Test
        void removeMemberFromTeam_should_throw_BusinessException_when_team_not_found() {
            // --- given ---
            long missingTeamId = 999L;
            Long userId = 101L;

            given(teamRepoTest.findById(missingTeamId))
                    .willReturn(Optional.empty());

            // --- when & then ---
            BusinessException exception = assertThrows(
                    BusinessException.class,
                    () -> teamServiceTest.removeMemberFromTeam(missingTeamId, userId)
            );

            assertEquals(ErrorCode.TEAM_ID_NOT_FOUND, exception.getErrorCode());

            verify(teamRepoTest, times(1)).findById(missingTeamId);
            verifyNoInteractions(userServiceTest, teamMemberRepoTest, teamMapperTest);
        }

        @Test
        void removeMemberFromTeam_should_propagate_exception_when_user_not_found() {
            // --- given ---
            long teamId = 10L;
            Long missingUserId = 999L;
            Team targetTeam = team(teamId, "Team A", "jojo@gmail.com");

            given(teamRepoTest.findById(teamId))
                    .willReturn(Optional.of(targetTeam));

            given(userServiceTest.findUserById(missingUserId))
                    .willThrow(new UsernameNotFoundException("User not found: " + missingUserId));

            // --- when & then ---
            assertThrows(
                    UsernameNotFoundException.class,
                    () -> teamServiceTest.removeMemberFromTeam(teamId, missingUserId)
            );

            verify(teamRepoTest, times(1)).findById(teamId);
            verify(userServiceTest, times(1)).findUserById(missingUserId);
            verifyNoInteractions(teamMemberRepoTest, teamMapperTest);
        }
    }
}
