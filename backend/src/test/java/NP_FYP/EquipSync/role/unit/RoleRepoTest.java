package NP_FYP.EquipSync.role.unit;

import NP_FYP.EquipSync.Role.Role;
import NP_FYP.EquipSync.Role.repo.RoleRepository;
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
public class RoleRepoTest {
    @Autowired
    private RoleRepository roleRepoTest;

    // ************************************ findByName ************************************
    @Nested
    class FindByName {
        @Test
        void findByName_should_return_role_when_name_matches() {
            // --- given ---
            Role savedRole = roleRepoTest.save(role("ROLE_OPERATOR"));

            // --- when ---
            Optional<Role> result = roleRepoTest.findByName("ROLE_OPERATOR");

            // --- then ---
            assertTrue(result.isPresent());
            assertAll("Saved role fields",
                    () -> assertNotNull(result.get().getRoleId()),
                    () -> assertEquals(savedRole.getName(), result.get().getName())
            );
        }

        @Test
        void findByName_should_return_empty_when_name_does_not_exist() {
            // --- given ---
            roleRepoTest.save(role("ROLE_OPERATOR"));

            // --- when ---
            Optional<Role> result = roleRepoTest.findByName("ROLE_NON_EXISTENT");

            // --- then ---
            assertTrue(result.isEmpty());
        }
    }
}
