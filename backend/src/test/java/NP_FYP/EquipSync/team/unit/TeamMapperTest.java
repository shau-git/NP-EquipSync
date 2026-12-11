package NP_FYP.EquipSync.team.unit;

import NP_FYP.EquipSync.team.DTO.*;
import NP_FYP.EquipSync.team.Team;
import NP_FYP.EquipSync.team.TeamMember;
import NP_FYP.EquipSync.team.mapper.TeamMapper;
import NP_FYP.EquipSync.user.User;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.List;


import static NP_FYP.EquipSync.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;


public class TeamMapperTest {
    private final TeamMapper teamMapperTest = new TeamMapper();


    // ************************************ toTeamActionResponseDTO ************************************
    @Nested
    class TeamActionResponseDTO_Mapping {
        @Test
        void should_map_message_and_team_response_dto() {
            // --- given ---
            User user_1 = user(101L, "Johnny Joestar", "jojo@gmail.com");
            User user_2 = user(102L, "Gyro Zeppeli", "gyro@gmail.com");
            Team Team_A = team(5L, "Team A", user_1.getEmail());

            TeamMember activeMember = member(10L, user_1, Team_A, false);
            TeamMember removedMember = member(11L, user_2, Team_A, true);
            String message = "Team created successfully";

            // --- when ---
            TeamActionResponseDTO result = teamMapperTest.toTeamActionResponseDTO(
                    Team_A,
                    List.of(activeMember, removedMember),
                    message
            );

            // --- then ---
            assertNotNull(result);
            assertAll("TeamActionResponseDTO mapping",
                    // Action message
                    () -> assertEquals(message, result.message()),

                    // Nested TeamResponseDTO fields
                    () -> assertEquals(5L, result.team().teamId()),
                    () -> assertEquals("Team A", result.team().name()),

                    // Nested roster split inside TeamResponseDTO
                    () -> assertEquals(1, result.team().teamMember().active().size()),
                    () -> assertEquals("jojo@gmail.com", result.team().teamMember().active().get(0).email()),
                    () -> assertEquals(1, result.team().teamMember().removed().size()),
                    () -> assertEquals("gyro@gmail.com", result.team().teamMember().removed().get(0).email())
            );
        }

        @Test
        void should_map_message_and_team_with_empty_roster_when_members_is_null_or_empty() {
            // --- given ---
            Team Team_A = team(5L, "Team A", null);
            String message = "Team updated successfully";

            // --- when ---
            TeamActionResponseDTO fromNull = teamMapperTest.toTeamActionResponseDTO(Team_A, null, message);
            TeamActionResponseDTO fromEmpty = teamMapperTest.toTeamActionResponseDTO(Team_A, List.of(), message);

            // --- then ---
            assertAll("TeamActionResponseDTO with null or empty member list",
                    // Null members input
                    () -> assertEquals(message, fromNull.message()),
                    () -> assertEquals("Team A", fromNull.team().name()),
                    () -> assertTrue(fromNull.team().teamMember().active().isEmpty()),
                    () -> assertTrue(fromNull.team().teamMember().removed().isEmpty()),

                    // Empty members input
                    () -> assertEquals(message, fromEmpty.message()),
                    () -> assertEquals("Team A", fromEmpty.team().name()),
                    () -> assertTrue(fromEmpty.team().teamMember().active().isEmpty()),
                    () -> assertTrue(fromEmpty.team().teamMember().removed().isEmpty())
            );
        }
    }



    // ************************************ toTeamMemberActionResponseDTO ************************************
    @Nested
    class TeamMemberActionDTO_Mapping {
        @Test
        void should_map_message_and_roster_with_active_and_removed_members() {
            // --- given ---
            User user_1 = user(101L, "Johnny Joestar", "jojo@gmail.com");
            User user_2 = user(102L,"Gyro Zeppeli", "gyro@gmail.com");
            Team Team_A = team(1L,"Team A", user_1.getEmail());

            TeamMember activeMember = member(10L,user_1, Team_A, false);
            TeamMember removedMember = member(11L,user_2, Team_A, true);
            String message = "Member added to team successfully";

            // --- when ---
            TeamMemberActionResponseDTO result = teamMapperTest.toTeamMemberActionResponseDTO(
                    List.of(activeMember, removedMember),
                    message
            );

            // --- then ---
            assertNotNull(result);
            assertAll("TeamMemberActionResponseDTO mapping",
                    // Action message
                    () -> assertEquals(message, result.message()),

                    // Active member in roster
                    () -> assertEquals(1, result.teamMember().active().size()),
                    () -> assertEquals("jojo@gmail.com", result.teamMember().active().get(0).email()),
                    () -> assertFalse(result.teamMember().active().get(0).removed()),

                    // Removed member in roster
                    () -> assertEquals(1, result.teamMember().removed().size()),
                    () -> assertEquals("gyro@gmail.com", result.teamMember().removed().get(0).email()),
                    () -> assertTrue(result.teamMember().removed().get(0).removed())
            );
        }

        @Test
        void should_map_message_with_empty_roster_when_members_is_null_or_empty() {
            // --- given ---
            String message = "Team roster updated";

            // --- when ---
            TeamMemberActionResponseDTO fromNull = teamMapperTest.toTeamMemberActionResponseDTO(null, message);
            TeamMemberActionResponseDTO fromEmpty = teamMapperTest.toTeamMemberActionResponseDTO(List.of(), message);

            // --- then ---
            assertAll("Empty roster in TeamMemberActionResponseDTO",
                    // Null members input
                    () -> assertEquals(message, fromNull.message()),
                    () -> assertTrue(fromNull.teamMember().active().isEmpty()),
                    () -> assertTrue(fromNull.teamMember().removed().isEmpty()),

                    // Empty members input
                    () -> assertEquals(message, fromEmpty.message()),
                    () -> assertTrue(fromEmpty.teamMember().active().isEmpty()),
                    () -> assertTrue(fromEmpty.teamMember().removed().isEmpty())
            );
        }
    }


    // ************************************ from_Team_ListTeamMember_to_TeamResponseDTO ************************************
    @Nested
    class TeamResponseDTO_Mapping {
        @Test
        void should_map_team_fields_and_member_roster() {
            // --- given ---
            User user_1 = user(101L, "Johnny Joestar", "jojo@gmail.com");
            User user_2 = user(102L, "Gyro Zeppeli", "gyro@gmail.com");
            Team Team_A = team(5L, "Team A", user_1.getEmail());

            TeamMember activeMember = member(10L, user_1, Team_A, false);
            TeamMember removedMember = member(11L, user_2, Team_A, true);

            // --- when ---
            TeamResponseDTO result = teamMapperTest.from_Team_ListTeamMember_to_TeamResponseDTO(Team_A,List.of(activeMember, removedMember));

            // --- then ---
            assertNotNull(result);
            assertAll("TeamResponseDTO mapping",
                    // Team core and audit fields
                    () -> assertEquals(5L, result.teamId()),
                    () -> assertEquals("Team A", result.name()),
                    () -> assertEquals(LocalDate.of(2026, 12, 1), result.createdDate()),
                    () -> assertEquals(LocalDate.of(2026, 12, 5), result.lastModifiedDate()),
                    () -> assertEquals("jojo@gmail.com", result.createdBy()),
                    () -> assertEquals("jojo@gmail.com", result.lastModifiedBy()),

                    // Active and removed members in nested roster DTO
                    () -> assertEquals(1, result.teamMember().active().size()),
                    () -> assertEquals("jojo@gmail.com", result.teamMember().active().get(0).email()),
                    () -> assertEquals(1, result.teamMember().removed().size()),
                    () -> assertEquals("gyro@gmail.com", result.teamMember().removed().get(0).email())
            );
        }

        @Test
        void should_map_team_with_empty_roster_when_members_is_null_or_empty() {
            // --- given ---
            Team Team_A = team(5L, "Team A", null);

            // --- when ---
            TeamResponseDTO fromNull = teamMapperTest.from_Team_ListTeamMember_to_TeamResponseDTO(Team_A, null);
            TeamResponseDTO fromEmpty = teamMapperTest.from_Team_ListTeamMember_to_TeamResponseDTO(Team_A, List.of());

            // --- then ---
            assertAll("TeamResponseDTO with empty roster",
                    // Null members input
                    () -> assertEquals("Team A", fromNull.name()),
                    () -> assertTrue(fromNull.teamMember().active().isEmpty()),
                    () -> assertTrue(fromNull.teamMember().removed().isEmpty()),

                    // Empty members input
                    () -> assertEquals("Team A", fromEmpty.name()),
                    () -> assertTrue(fromEmpty.teamMember().active().isEmpty()),
                    () -> assertTrue(fromEmpty.teamMember().removed().isEmpty())
            );
        }
    }



    @Nested
    class TeamMemberDTO_Mapping {

        // ************************************ from_TeamMember_to_TeamMemberResponseDTO ************************************
        @ParameterizedTest
        @ValueSource(booleans = {false, true})
        void should_map_team_member_toTeamMemberDTO(boolean removed) {
            // --- given ---
            User user_1 = user(101L,"Johnny Joestar", "jojo@gmail.com");
            Team Team_A = team(1L,"Team A", user_1.getEmail());

            TeamMember member_1 = member(10L, user_1, Team_A, removed);

            // --- when ---
            TeamMemberDTO result = teamMapperTest.from_TeamMember_to_TeamMemberResponseDTO(member_1);

            // --- then ---
            assertAll("Mapped TeamMemberDTO list",
                    // User details from nested User entity
                    () -> assertEquals(101L, result.userId()),
                    () -> assertEquals("Johnny Joestar", result.name()),
                    () -> assertEquals("jojo@gmail.com", result.email()),

                    // Only difference: active vs removed flag
                    () -> assertEquals(removed, result.removed())
            );
        }


        // ************************************ from_ListTeamMember_to_TeamMemberDTOList ************************************
        @Test
        void should_map_all_team_members_to_dto_list() {
            // --- given ---
            User user_1 = user(101L,"Johnny Joestar", "jojo@gmail.com");
            User user_2 = user(102L,"Gyro Zeppeli", "gyro@gmail.com");
            Team Team_A = team(1L,"Team A", user_1.getEmail());

            TeamMember member_1 = member(10L, user_1, Team_A, false);
            TeamMember member_2 = member( 11L, user_2, Team_A, true);

            // --- when ---
            List<TeamMemberDTO> result = teamMapperTest.from_ListTeamMember_to_TeamMemberDTOList(List.of(member_1, member_2));

            // --- then ---
            assertEquals(2, result.size());
            assertAll("Mapped TeamMemberDTO list",
                    // First member (active)
                    () -> assertEquals(101L, result.get(0).userId()),
                    () -> assertEquals("Johnny Joestar", result.get(0).name()),
                    () -> assertEquals("jojo@gmail.com", result.get(0).email()),
                    () -> assertFalse(result.get(0).removed()),

                    // Second member (removed)
                    () -> assertEquals(102L, result.get(1).userId()),
                    () -> assertEquals("Gyro Zeppeli", result.get(1).name()),
                    () -> assertEquals("gyro@gmail.com", result.get(1).email()),
                    () -> assertTrue(result.get(1).removed())
            );
        }

        @Test
        void should_return_empty_list_when_members_is_null_or_empty() {
            // --- given & when ---
            List<TeamMemberDTO> fromNull = teamMapperTest.from_ListTeamMember_to_TeamMemberDTOList(null);
            List<TeamMemberDTO> fromEmpty = teamMapperTest.from_ListTeamMember_to_TeamMemberDTOList(List.of());

            // --- then ---
            assertAll("Null and empty list handling",
                    // Null input should return an empty list
                    () -> assertNotNull(fromNull),
                    () -> assertTrue(fromNull.isEmpty()),

                    // Empty list input should also return an empty list
                    () -> assertNotNull(fromEmpty),
                    () -> assertTrue(fromEmpty.isEmpty())
            );
        }
    }


    // ************************************ from_ListTeamMember_to_TeamMemberRosterDTO ************************************
    @Nested
    class TeamMemberRosterDTO_Mapping{
        @Test
        void should_separate_active_and_removed_members() {
            // --- given ---
            User user_1 = user(101L,"Johnny Joestar", "jojo@gmail.com");
            User user_2 = user(102L,"Gyro Zeppeli", "gyro@gmail.com");

            Team Team_A = team(1L,"Team A", user_1.getEmail());
            TeamMember activeMember = member(10L, user_1, Team_A, false);
            TeamMember removedMember = member( 11L,user_2, Team_A, true);

            // --- when ---
            TeamMemberRosterDTO roster = teamMapperTest.from_ListTeamMember_to_TeamMemberRosterDTO(
                    List.of(activeMember, removedMember)
            );

            // --- then ---
            assertAll("Roster split",
                    // active
                    () -> assertEquals(1, roster.active().size()),
                    () -> assertEquals(user_1.getEmail(), roster.active().get(0).email()),
                    () -> assertFalse(roster.active().get(0).removed()),

                    // removed
                    () -> assertEquals(1, roster.removed().size()),
                    () -> assertEquals(user_2.getEmail(), roster.removed().get(0).email()),
                    () -> assertTrue(roster.removed().get(0).removed())
            );
        }

        @Test
        void should_return_empty_lists_when_members_is_null_or_empty() {

            // --- given & when ---
            TeamMemberRosterDTO fromNull = teamMapperTest.from_ListTeamMember_to_TeamMemberRosterDTO(null);
            TeamMemberRosterDTO fromEmpty = teamMapperTest.from_ListTeamMember_to_TeamMemberRosterDTO(List.of());

            // --- then ---
            assertAll("Empty roster handling",
                    // Null input should yield empty active and removed lists
                    () -> assertTrue(fromNull.active().isEmpty()),
                    () -> assertTrue(fromNull.removed().isEmpty()),

                    // Empty list input should also yield empty active and removed lists
                    () -> assertTrue(fromEmpty.active().isEmpty()),
                    () -> assertTrue(fromEmpty.removed().isEmpty())
            );
        }
    }
}
