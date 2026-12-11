package NP_FYP.EquipSync.team.unit;

import NP_FYP.EquipSync.team.Team;
import NP_FYP.EquipSync.team.repo.TeamMemberRepository;
import NP_FYP.EquipSync.team.repo.TeamRepository;
import NP_FYP.EquipSync.user.User;
import NP_FYP.EquipSync.user.repo.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static NP_FYP.EquipSync.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@DataJpaTest
public class TeamRepoTest {

    @Autowired
    private TeamRepository teamRepoTest;

    @Autowired
    private TeamMemberRepository teamMemberRepoTest;

    @Autowired
    private UserRepository userRepoTest;

    @AfterEach
    void tearDown() {
        teamRepoTest.deleteAll();
    }

    // ************************************ findByName ************************************
    @Nested
    class FindByName {
        @Test
        void findByName_should_return_team_when_name_matches() {
            // --- given ---
            User creator = userRepoTest.save(user(null, "Johnny Joestar", "jojo@gmail.com"));
            Team savedTeam = teamRepoTest.save(team(null, "Team A", creator.getEmail()));

            // --- when ---
            Optional<Team> result = teamRepoTest.findByName("Team A");

            // --- then ---
            assertTrue(result.isPresent());
            assertAll("Saved team fields",
                    () -> assertEquals(savedTeam.getTeamId(), result.get().getTeamId()),
                    () -> assertEquals("Team A", result.get().getName()),
                    () -> assertEquals(creator.getEmail(), result.get().getCreatedBy())
            );
        }

        @Test
        void findByName_should_return_empty_when_name_does_not_exist() {
            // --- when ---
            Optional<Team> result = teamRepoTest.findByName("Nonexistent Team");

            // --- then ---
            assertTrue(result.isEmpty());
        }
    }



    // ************************************ findActiveTeamsByUserId ************************************
    @Nested
    class FindActiveTeamsByUserId {
        @Test
        void findActiveTeamsByUserId_should_return_only_non_removed_teams_without_duplicates() {
            // --- given ---
            User targetUser = userRepoTest.save(user(null, "Gyro Zeppeli", "gyro@gmail.com"));
            User otherUser = userRepoTest.save(user(null, "Johnny Joestar", "jojo@gmail.com"));

            Team activeTeam = teamRepoTest.save(team(null, "Active Team", otherUser.getEmail()));
            Team removedTeam = teamRepoTest.save(team(null, "Removed Team", otherUser.getEmail()));

            teamMemberRepoTest.save(member(null, targetUser, activeTeam, false));
            teamMemberRepoTest.save(member(null, targetUser, removedTeam, true));

            // --- when ---
            List<Team> activeTeams = teamRepoTest.findActiveTeamsByUserId(targetUser.getUserId());

            // --- then ---
            assertAll("Active teams for user",
                    () -> assertEquals(1, activeTeams.size()),
                    () -> assertEquals(activeTeam.getTeamId(), activeTeams.get(0).getTeamId()),
                    () -> assertFalse(activeTeams.stream().anyMatch(t -> t.getTeamId().equals(removedTeam.getTeamId())))
            );
        }
    }


}
