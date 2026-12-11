package NP_FYP.EquipSync.role.unit;

import NP_FYP.EquipSync.Role.Role;
import NP_FYP.EquipSync.Role.repo.RoleRepository;
import NP_FYP.EquipSync.Role.service.RoleService;
import NP_FYP.EquipSync.common.exception.BusinessException;
import NP_FYP.EquipSync.common.exception.ErrorCode;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static NP_FYP.EquipSync.TestFixtures.*;

@ExtendWith(MockitoExtension.class)
public class RoleServiceTest {

    @InjectMocks
    private RoleService roleServiceTest;

    @Mock
    private RoleRepository roleRepoTest;

    @ParameterizedTest
    @ValueSource(strings = {"ROLE_OPERATOR","ROLE_ENGINEER", "ROLE_OVEN_MANAGER", "ROLE_ADMIN"})
    void findRoleByName_should_find_role_and_return_the_role_by_name(String roleName) {
        // --- given ---
        Role expectedRole = role(roleName);
        given(roleRepoTest.findByName(roleName))
                .willReturn(Optional.of(expectedRole));

        // --- when ---
        Role actualRole = roleServiceTest.findRoleByName(roleName);

        // --- then ---
        assertNotNull(actualRole);
        assertEquals(actualRole.getName(), roleName);
        verify(roleRepoTest, times(1)).findByName(roleName);
    }



    @ParameterizedTest
    @ValueSource(strings = {"ROLE_OPERATOR","ROLE_ENGINEER", "ROLE_OVEN_MANAGER", "ROLE_ADMIN"})
    void findRoleByName_should_throw_BusinessException_if_roleName_not_found(String roleName) {
        // --- given ---
        given(roleRepoTest.findByName(roleName))
                .willReturn(Optional.empty());

        // --- when & then ---
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> roleServiceTest.findRoleByName(roleName)
        );

        assertAll("BusinessException details",
                () -> assertEquals(ErrorCode.ROLE_NOT_FOUND, exception.getErrorCode()),
                () -> assertTrue(exception.getMessage().contains("Role not found: " + roleName))
        );
        verify(roleRepoTest, times(1)).findByName(roleName);

    }
}
