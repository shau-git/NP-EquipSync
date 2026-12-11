package NP_FYP.EquipSync.team.unit;

import NP_FYP.EquipSync.team.Team;
import NP_FYP.EquipSync.team.TeamMember;
import NP_FYP.EquipSync.team.repo.TeamMemberRepository;
import NP_FYP.EquipSync.team.repo.TeamRepository;
import NP_FYP.EquipSync.user.User;
import NP_FYP.EquipSync.user.repo.UserRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static NP_FYP.EquipSync.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
public class TeamMemberRepoTest {

    @Autowired
    private TeamMemberRepository teamMemberRepoTest;

    @Autowired
    private TeamRepository teamRepoTest;

    @Autowired
    private UserRepository userRepoTest;

    // ************************************ existsActiveMember ************************************
    @Nested
    class ExistsActiveMember {
        @Test
        void existsActiveMember_should_return_true_when_member_is_not_removed() {
            // --- given ---
            User owner = userRepoTest.save(user(null, "Johnny Joestar", "jojo@gmail.com"));
            User memberUser = userRepoTest.save(user(null, "Gyro Zeppeli", "gyro@gmail.com"));
            Team savedTeam = teamRepoTest.save(team(null, "Team A", owner.getEmail()));
            teamMemberRepoTest.save(member(null, memberUser, savedTeam, false));

            // --- when ---
            boolean exists = teamMemberRepoTest.existsActiveMember(savedTeam.getTeamId(), memberUser.getUserId());

            // --- then ---
            assertTrue(exists);
        }


        @Test
        void existsActiveMember_should_return_false_when_member_is_removed_or_absent() {
            // --- given ---
            User owner = userRepoTest.save(user(null, "Johnny Joestar", "jojo@gmail.com"));
            User removedUser = userRepoTest.save(user(null, "Gyro Zeppeli", "gyro@gmail.com"));
            User absentUser = userRepoTest.save(user(null, "Diego Brando", "diego@gmail.com"));
            Team savedTeam = teamRepoTest.save(team(null, "Team A", owner.getEmail()));
            teamMemberRepoTest.save(member(null, removedUser, savedTeam, true));

            // --- when & then ---
            assertAll("existsActiveMember negative cases",
                    () -> assertFalse(teamMemberRepoTest.existsActiveMember(savedTeam.getTeamId(), removedUser.getUserId())),
                    () -> assertFalse(teamMemberRepoTest.existsActiveMember(savedTeam.getTeamId(), absentUser.getUserId()))
            );
        }
    }




    // ************************************ findMember ************************************
    @Nested
    class FindMember {
        @Test
        void findMember_should_return_membership_even_when_soft_deleted() {
            // --- given ---
            User owner = userRepoTest.save(user(null, "Johnny Joestar", "jojo@gmail.com"));
            User memberUser = userRepoTest.save(user(null, "Gyro Zeppeli", "gyro@gmail.com"));
            Team savedTeam = teamRepoTest.save(team(null, "Team A", owner.getEmail()));
            TeamMember savedMember = teamMemberRepoTest.save(member(null, memberUser, savedTeam, true));

            // --- when ---
            Optional<TeamMember> found = teamMemberRepoTest.findMember(savedTeam.getTeamId(), memberUser.getUserId());

            // --- then ---
            assertTrue(found.isPresent());
            assertAll("Found soft-deleted membership",
                    () -> assertEquals(savedMember.getMemberId(), found.get().getMemberId()),
                    () -> assertTrue(found.get().isRemoved())
            );
        }

        @Test
        void findMember_should_return_empty_when_membership_does_not_exist() {
            // --- given ---
            User owner = userRepoTest.save(user(null, "Johnny Joestar", "jojo@gmail.com"));
            User nonMember = userRepoTest.save(user(null, "Gyro Zeppeli", "gyro@gmail.com"));
            Team savedTeam = teamRepoTest.save(team(null, "Team A", owner.getEmail()));

            // --- when ---
            Optional<TeamMember> found = teamMemberRepoTest.findMember(savedTeam.getTeamId(), nonMember.getUserId());

            // --- then ---
            assertTrue(found.isEmpty());
        }
    }


}
