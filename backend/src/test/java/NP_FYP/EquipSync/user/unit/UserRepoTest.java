package NP_FYP.EquipSync.user.unit;

import NP_FYP.EquipSync.Role.Role;
import NP_FYP.EquipSync.Role.repo.RoleRepository;
import NP_FYP.EquipSync.user.User;
import NP_FYP.EquipSync.user.repo.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static NP_FYP.EquipSync.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ActiveProfiles("test")
@DataJpaTest
public class UserRepoTest {
    @Autowired
    private UserRepository userRepoTest;

    @Autowired
    private RoleRepository roleRepoTest;

    @AfterEach
    void tearDown() {
        userRepoTest.deleteAll();
    }

    // ************************************ findByEmailIgnoreCase ************************************
    @Nested
    class FindByEmailIgnoreCase {
        @Test
        void findByEmailIgnoreCase_should_return_user_when_email_matches_ignoring_case() {
            // --- given ---
            User savedUser = userRepoTest.save(user(null, "Johnny", "jojo@gmail.com"));

            // --- when ---
            Optional<User> result = userRepoTest.findByEmailIgnoreCase("JoJO@gmail.com");

            // --- then ---
            assertTrue(result.isPresent());
            User actualUser = result.get();
            assertAll("Saved user fields",
                    () -> assertNotNull(actualUser.getUserId()),
                    () -> assertEquals(savedUser.getEmail(), actualUser.getEmail()),
                    () -> assertEquals(savedUser.getName(), actualUser.getName())
            );
        }

        @Test
        void findByEmailIgnoreCase_should_return_empty_when_email_does_not_exist() {
            // --- given ---
            userRepoTest.save(user(null, "Johnny", "jojo@gmail.com"));

            // --- when ---
            Optional<User> result = userRepoTest.findByEmailIgnoreCase("missing@gmail.com");

            // --- then ---
            assertTrue(result.isEmpty());
        }
    }


    // ************************************ countByRoles_Name ************************************
    @Nested
    class CountByRoles_Name {
        @Test
        void countByRoles_Name_should_return_number_of_users_holding_role() {
            // --- given ---
            Role operatorRole = roleRepoTest.save(role("ROLE_OPERATOR"));
            Role adminRole = roleRepoTest.save(role("ROLE_ADMIN"));
            Role engineerRole = roleRepoTest.save(role("ROLE_ENGINEER"));
            Role ovenManagerRole = roleRepoTest.save(role("ROLE_OVEN_MANAGER"));

            User user1 = user(null, "Johnny Joestar", "jojo@gmail.com", operatorRole, engineerRole, ovenManagerRole);
            User user2 = user(null, "Gyro Zeppeli", "gyro@gmail.com", operatorRole, ovenManagerRole);
            User user3 = user(null, "Diego Brando", "diego@gmail.com", operatorRole, adminRole);

            userRepoTest.save(user1);
            userRepoTest.save(user2);
            userRepoTest.save(user3);

            // --- when ---
            int operatorCount = userRepoTest.countByRoles_Name("ROLE_OPERATOR");
            int adminCount = userRepoTest.countByRoles_Name("ROLE_ADMIN");
            int engineerCount = userRepoTest.countByRoles_Name("ROLE_ENGINEER");
            int ovenManagerCount = userRepoTest.countByRoles_Name("ROLE_OVEN_MANAGER");
            int missingRoleCount = userRepoTest.countByRoles_Name("ROLE_UNASSIGNED");

            // --- then ---
            assertAll("User counts by role name",
                    () -> assertEquals(3, operatorCount),
                    () -> assertEquals(1, adminCount),
                    () -> assertEquals(1, engineerCount),
                    () -> assertEquals(2, ovenManagerCount),
                    () -> assertEquals(0, missingRoleCount)
            );
        }
    }
}
