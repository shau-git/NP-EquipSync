package NP_FYP.EquipSync.user.unit;

import NP_FYP.EquipSync.Role.Role;
import NP_FYP.EquipSync.user.DTO.UserResponseDTO;
import NP_FYP.EquipSync.user.User;
import NP_FYP.EquipSync.user.mapper.UserMapper;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static NP_FYP.EquipSync.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class UserMapperTest {

    private final UserMapper userMapperTest = new UserMapper();

    // ************************************ from_User_to_UserResponseDTO ************************************
    @Nested
    class UserResponseDTO_Mapping {
        @Test
        void should_map_UserResponseDTO() {
            // --- given ---
            Set<String> expectedRoles = new HashSet<>();

            Role operatorRole = role("ROLE_OPERATOR");
            expectedRoles.add(operatorRole.getName());

            User user = user(10L, "Johnny Joestar", "jojo@gmail.com", operatorRole);

            // --- when ---
            UserResponseDTO userResponseDTO = userMapperTest.from_User_to_UserResponseDTO(user);

            // --- then ---
            assertEquals(user.getUserId(), userResponseDTO.userId());
            assertEquals(user.getName(), userResponseDTO.name());
            assertEquals(user.getEmail(), userResponseDTO.email());
            assertEquals(expectedRoles, userResponseDTO.roles());
        }
    }
}
