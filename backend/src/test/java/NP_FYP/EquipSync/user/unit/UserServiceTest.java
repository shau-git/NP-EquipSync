package NP_FYP.EquipSync.user.unit;

import NP_FYP.EquipSync.Role.Role;
import NP_FYP.EquipSync.Role.service.RoleService;
import NP_FYP.EquipSync.common.exception.BusinessException;
import NP_FYP.EquipSync.common.exception.ErrorCode;
import NP_FYP.EquipSync.user.DTO.UserResponseDTO;
import NP_FYP.EquipSync.user.User;
import NP_FYP.EquipSync.user.mapper.UserMapper;
import NP_FYP.EquipSync.user.repo.UserRepository;
import NP_FYP.EquipSync.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willReturn;
import static org.mockito.Mockito.*;
import static NP_FYP.EquipSync.TestFixtures.*;
@Slf4j
@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Spy
    @InjectMocks
    private UserService userServiceTest;

    @Mock
    private RoleService roleService;

    @Mock
    private UserRepository userRepoTest;

    @Spy
    private UserMapper userMapperTest = new UserMapper();


    // ************************************ registerUser ************************************
    @Nested
    class RegisterUser {
        @Test
        void registerUser_should_save_new_user_data() {
            // --- given ---
            String expectedEmail = "jojo@gmail.com";
            String expectedName = "Johnny Joestar";
            Role operatorRole = role("ROLE_OPERATOR");
            User expectedUser = user(101L, expectedName, expectedEmail, operatorRole);

            given(roleService.findRoleByName("ROLE_OPERATOR"))
                    .willReturn(operatorRole);

            given(userRepoTest.count())
                    .willReturn(1L);

            // willAnswer() computes the return value dynamically at runtime instead of returning a fixed object;
            // here it returns the first argument (index 0) passed into save() so the test gets the same User back.
            given(userRepoTest.save(any(User.class)))
                    .willAnswer(invocation -> invocation.getArgument(0));

            // --- when ---
            User savedUser = userServiceTest.registerUser(expectedName,expectedEmail );

            // --- then ---
            assertNotNull(savedUser);

            assertAll("Saved user fields",
                    () -> assertEquals(expectedUser.getEmail(), savedUser.getEmail()),
                    () -> assertEquals(expectedUser.getName(), savedUser.getName()),
                    () -> assertEquals(expectedUser.getAuthorities(), savedUser.getAuthorities())
            );

            //assertEquals(expectedUser.getAuthorities(), savedUser.getAuthorities());
            // Use any(User.class) because registerUser() builds a new User instance internally,
            // so matching a specific test instance would fail without custom equals()/hashCode().
            verify(userRepoTest, times(1)).save(any(User.class));
            verify(roleService, never()).findRoleByName("ROLE_ADMIN");
        }

        @Test
        void registerUser_should_save_and_assign_adminRole_for_first_new_user() {
            // --- given ---
            String expectedEmail = "jojo@gmail.com";
            String expectedName = "Johnny Joestar";
            Role operatorRole = role("ROLE_OPERATOR");
            Role adminRole = role("ROLE_ADMIN");
            User expectedUser = user(101L, expectedName, expectedEmail, operatorRole, adminRole);

            given(roleService.findRoleByName("ROLE_OPERATOR"))
                    .willReturn(operatorRole);

            given(userRepoTest.count())
                    .willReturn(0L);

            given(roleService.findRoleByName("ROLE_ADMIN"))
                    .willReturn(adminRole);

            // willAnswer() computes the return value dynamically at runtime instead of returning a fixed object;
            // here it returns the first argument (index 0) passed into save() so the test gets the same User back.
            given(userRepoTest.save(any(User.class)))
                    .willAnswer(invocation -> invocation.getArgument(0));

            // --- when ---
            User savedUser = userServiceTest.registerUser(expectedName,expectedEmail );

            // --- then ---
            assertNotNull(savedUser);
            assertAll("Saved user fields",
                    () -> assertEquals(expectedUser.getEmail(), savedUser.getEmail()),
                    () -> assertEquals(expectedUser.getName(), savedUser.getName()),
                    () -> assertEquals(expectedUser.getAuthorities(), savedUser.getAuthorities())
            );
            // Use any(User.class) because registerUser() builds a new User instance internally,
            // so matching a specific test instance would fail without custom equals()/hashCode().
            verify(userRepoTest, times(1)).save(any(User.class));
            verify(roleService, times(1)).findRoleByName("ROLE_ADMIN");
        }
    }





    // ************************************ getCurrentUser ************************************
    @Nested
    class GetCurrentUser{
        @Test
        void getCurrentUser_should_find_user_email_with_case_ignored_and_return_in_UserResponseDTO() {
            // --- given ---
            String queryEmail = "JOJO@GMAIL.COM";
            Role operatorRole = role("ROLE_OPERATOR");
            // Convert to a Set<String> first so both sides are Sets (a List and a Set are never equal in Java).
            Set<String> expectedRoles = Set.of(operatorRole.getName());
            User expectedUser = user(101L,"Johnny Joestar", "jojo@gmail.com", operatorRole);

            // Stub repository lookup with the raw query email to verify case-insensitive handling is delegated properly
            given(userRepoTest.findByEmailIgnoreCase(queryEmail))
                    .willReturn(Optional.of(expectedUser));

            // --- when ---
            UserResponseDTO actualUserDTO = userServiceTest.getCurrentUser(queryEmail);

            // --- then ---
            assertNotNull(actualUserDTO);
            assertAll("Current user DTO fields",
                    () -> assertEquals(101L,actualUserDTO.userId()),
                    () -> assertEquals(expectedUser.getEmail(), actualUserDTO.email()),
                    () -> assertEquals(expectedUser.getName(), actualUserDTO.name()),
                    () -> assertEquals(expectedRoles, actualUserDTO.roles())
            );

            // Confirm both the repository lookup and DTO mapper were invoked once
            verify(userRepoTest, times(1)).findByEmailIgnoreCase(queryEmail);
            verify(userMapperTest, times(1)).from_User_to_UserResponseDTO(expectedUser);
        }
    }





    // ************************************ getByEmail ************************************
    @Nested
    class GetByEmail{
        @Test
        void getByEmail_should_find_user_email_with_case_ignored() {
            // --- given ---
            String queryEmail = "JOJO@GMAIL.COM";
            Role operatorRole = role("ROLE_OPERATOR");
            User expectedUser = user(101L,"Johnny Joestar", "jojo@gmail.com", operatorRole);

            // Mock repository returning a matching user regardless of email casing
            given(userRepoTest.findByEmailIgnoreCase(queryEmail))
                    .willReturn(Optional.of(expectedUser));

            // --- when ---
            User actualUser = userServiceTest.getByEmail(queryEmail);

            // --- then ---
            assertNotNull(actualUser);
            assertAll("User fields",
                    () -> assertEquals(101L, actualUser.getUserId()),
                    () -> assertEquals(expectedUser.getEmail(), actualUser.getEmail()),
                    () -> assertEquals(expectedUser.getName(), actualUser.getName()),
                    () -> assertEquals(expectedUser.getAuthorities(), actualUser.getAuthorities())
            );
            verify(userRepoTest, times(1)).findByEmailIgnoreCase(queryEmail);
        }


        @Test
        void getByEmail_should_throw_UsernameNotFoundException_if_email_not_found() {
            // --- given ---
            String nonExistentEmail = "unknown@gmail.com";

            // Return empty Optional to simulate no matching record in the database
            given(userRepoTest.findByEmailIgnoreCase(nonExistentEmail))
                    .willReturn(Optional.empty());

            // --- when & then ---
            // Verify getByEmail throws UsernameNotFoundException and includes the searched email in the message
            UsernameNotFoundException exception = assertThrows(
                    UsernameNotFoundException.class,
                    () -> userServiceTest.getByEmail(nonExistentEmail)
            );

            assertTrue(exception.getMessage().contains(nonExistentEmail));
            verify(userRepoTest, times(1)).findByEmailIgnoreCase(nonExistentEmail);
        }
    }





    // ************************************ findAll ************************************
    @Nested
    class FindAll{
        @Test
        void findAll_should_find_all_user_and_return_in_UserResponseDTO(){
            // --- given ---
            Role operatorRole = role("ROLE_OPERATOR");
            User expectedUser1 = user(101L,"Johnny Joestar", "jojo@gmail.com", operatorRole);
            User expectedUser2 = user(102L, "Gyro Zeppeli", "gyro@gmail.com", operatorRole);
            List<User> expectedUserList = List.of(expectedUser1, expectedUser2);

            // Stub repository to return all sample users
            given(userRepoTest.findAll())
                    .willReturn(expectedUserList);

            // --- when ---
            List<UserResponseDTO> responseDTO = userServiceTest.findAll();

            // --- then ---
            assertAll("Mapped user list",
                    () -> assertEquals(expectedUserList.size(), responseDTO.size()),
                    () -> assertEquals("Johnny Joestar", responseDTO.get(0).name()),
                    () -> assertEquals("gyro@gmail.com", responseDTO.get(1).email())
            );

            // Verify findAll() was called once and every User was mapped to a DTO
            verify(userRepoTest, times(1)).findAll();
            verify(userMapperTest, times(expectedUserList.size())).from_User_to_UserResponseDTO(any(User.class));
        }
    }




    // ************************************ addRole ************************************
    @Nested
    class AddRole {
        @ParameterizedTest
        @ValueSource(strings = {"ROLE_ENGINEER", "ROLE_OVEN_MANAGER", "ROLE_ADMIN"})
        void addRole_should_assign_role_when_user_does_not_have_role(String newRoleName) {
            // --- given ---
            Long userId = 101L;
            Role operatorRole = role("ROLE_OPERATOR");
            Role newRole = role(newRoleName);
            User existingUser = user( userId,"Johnny Joestar", "jojo@gmail.com", operatorRole);

            willReturn(existingUser)
                    .given(userServiceTest)
                    .findUserById(userId);

            given(roleService.findRoleByName(newRoleName))
                    .willReturn(newRole);

            given(userRepoTest.save(any(User.class)))
                    .willAnswer(invocation -> invocation.getArgument(0));

            // --- when ---
            UserResponseDTO updatedUserDTO = userServiceTest.addRole(userId, newRoleName);

            // --- then ---
            assertNotNull(updatedUserDTO);
            assertAll("Updated user DTO after adding " + newRoleName,
                    () -> assertEquals(userId, updatedUserDTO.userId()),
                    () -> assertEquals(Set.of("ROLE_OPERATOR", newRoleName), updatedUserDTO.roles())
            );

            verify(userServiceTest, times(1)).findUserById(userId);
            verify(roleService, times(1)).findRoleByName(newRoleName);
            verify(userRepoTest, times(1)).save(any(User.class));
            verify(userMapperTest, times(1)).from_User_to_UserResponseDTO(any(User.class));
            verify(userServiceTest, times(1)).hasRole(existingUser, newRoleName);
        }


        @Test
        void addRole_should_throw_BusinessException_when_user_already_has_that_role() {
            // --- given ---
            Long userId = 101L;
            String adminRoleName = "ROLE_ADMIN";
            Role adminRole = role(adminRoleName);
            Role operatorRole = role("ROLE_OPERATOR");
            User existingUser = user(userId, "Johnny Joestar", "jojo@gmail.com", operatorRole, adminRole);

            // Stub spy
            willReturn(existingUser)
                    .given(userServiceTest)
                    .findUserById(userId);

            given(roleService.findRoleByName(adminRole.getName()))
                    .willReturn(adminRole);

            // --- when & then ---
            // Verify addRole throws BusinessException and includes the existing user role in the message
            BusinessException exception = assertThrows(
                    BusinessException.class,
                    () -> userServiceTest.addRole(userId, adminRoleName)
            );

            assertAll("Duplicate role exception",
                    () -> assertEquals(ErrorCode.ROLE_ALREADY_ASSIGNED, exception.getErrorCode()),
                    () -> assertTrue(exception.getMessage().contains("User already has role " + adminRoleName))
            );
            verify(userServiceTest, times(1)).findUserById(userId);
            verify(userServiceTest, times(1)).hasRole(existingUser, adminRoleName);
            verify(roleService, times(1)).findRoleByName(adminRoleName);
            verify(userRepoTest, never()).save(any(User.class));
            verify(userMapperTest, never()).from_User_to_UserResponseDTO(any(User.class));
        }
    }



    // ************************************ removeRole ************************************
    @Nested
    class RemoveRole{

        @Test
        void removeRole_should_remove_admin_role_if_there_is_more_than_1_admin_in_db(){
            // --- given ---
            Long userId = 101L;
            String adminRoleName = "ROLE_ADMIN";
            Role adminRole = role(adminRoleName);
            Role operatorRole = role("ROLE_OPERATOR");
            User existingUser = user(userId, "Johnny Joestar", "jojo@gmail.com", operatorRole, adminRole);

            // Stub spy, because userServiceTest is either @InjectMock or @Spy, so you cannot mock the return value, but only use spy
            willReturn(existingUser)
                    .given(userServiceTest)
                    .findUserById(userId);

            given(userRepoTest.countByRoles_Name(adminRoleName)).willReturn(2);

            given(userRepoTest.save(any(User.class)))
                    .willAnswer(invocation -> invocation.getArgument(0));

            // --- when ---
            UserResponseDTO updatedUserDTO = userServiceTest.removeRole(userId, adminRoleName);

            // --- then ---
            assertNotNull(updatedUserDTO);
            assertAll("Updated user DTO after removing admin role",
                    () -> assertEquals(userId, updatedUserDTO.userId()),
                    () -> assertEquals(Set.of("ROLE_OPERATOR"), updatedUserDTO.roles())
            );

            verify(userServiceTest, times(1)).findUserById(userId);
            verify(userServiceTest, times(1)).hasRole(existingUser, adminRoleName);
            verify(userRepoTest, times(1)).countByRoles_Name(adminRoleName);
            verify(userRepoTest, times(1)).save(any(User.class));
            verify(userMapperTest, times(1)).from_User_to_UserResponseDTO(any(User.class));
        }

        @Test
        void removeRole_should_throw_BusinessException_when_removing_last_admin() {
            // --- given ---
            Long userId = 101L;
            String adminRoleName = "ROLE_ADMIN";
            Role operatorRole = role("ROLE_OPERATOR");
            Role adminRole = role(adminRoleName);
            User existingUser = user(userId, "Johnny Joestar", "jojo@gmail.com", operatorRole, adminRole);

            willReturn(existingUser)
                    .given(userServiceTest)
                    .findUserById(userId);

            given(userRepoTest.countByRoles_Name("ROLE_ADMIN")).willReturn(1);

            // --- when & then ---
            BusinessException exception = assertThrows(
                    BusinessException.class,
                    () -> userServiceTest.removeRole(userId, "ROLE_ADMIN")
            );

            assertEquals(ErrorCode.LAST_ADMIN_CANNOT_BE_REMOVED, exception.getErrorCode());

            verify(userServiceTest, times(1)).findUserById(userId);
            verify(userServiceTest, times(1)).hasRole(existingUser, adminRoleName);
            verify(userRepoTest, never()).save(any(User.class));
            verify(userMapperTest, never()).from_User_to_UserResponseDTO(any(User.class));
        }


        @Test
        void removeRole_should_throw_BusinessException_if_remove_operator() {
            // --- given ---
            Long userId = 101L;
            String operatorRoleName = "ROLE_OPERATOR";
            Role operatorRole = role(operatorRoleName);
            Role adminRole = role("ROLE_ADMIN");
            User existingUser = user(userId, "Johnny Joestar", "jojo@gmail.com", operatorRole, adminRole);

            willReturn(existingUser)
                    .given(userServiceTest)
                    .findUserById(userId);

            // --- when & then ---
            BusinessException exception = assertThrows(
                    BusinessException.class,
                    () -> userServiceTest.removeRole(userId, operatorRoleName)
            );

            assertEquals(ErrorCode.ROLE_OPERATOR_CANNOT_BE_REMOVED, exception.getErrorCode());
            verify(userRepoTest, never()).save(any(User.class));
            verify(userMapperTest, never()).from_User_to_UserResponseDTO(any(User.class));
        }

        @ParameterizedTest
        @ValueSource(strings = {"ROLE_ENGINEER", "ROLE_OVEN_MANAGER"})
        void removeRole_should_remove_role_if_user_holds_the_role(String roleName) {
            // --- given ---
            Long userId = 101L;
            Role roleToRemove = role(roleName);
            Role operatorRole = role("ROLE_OPERATOR");
            User existingUser = user(userId, "Johnny Joestar", "jojo@gmail.com", operatorRole, roleToRemove);

            willReturn(existingUser)
                    .given(userServiceTest)
                    .findUserById(userId);

            given(userRepoTest.save(any(User.class)))
                    .willAnswer(invocation -> invocation.getArgument(0));

            // --- when ---
            UserResponseDTO updatedUserDTO = userServiceTest.removeRole(userId, roleName);

            // --- then ---
            assertNotNull(updatedUserDTO);
            assertAll("Updated user DTO after removing " + roleName,
                    () -> assertEquals(userId, updatedUserDTO.userId()),
                    () -> assertEquals(Set.of("ROLE_OPERATOR"), updatedUserDTO.roles())
            );

            verify(userServiceTest, times(1)).findUserById(userId);
            verify(userServiceTest, times(1)).hasRole(existingUser, roleName);
            verify(userRepoTest, times(1)).save(any(User.class));
            verify(userMapperTest, times(1)).from_User_to_UserResponseDTO(any(User.class));
        }


        @Test
        void removeRole_should_throw_BusinessException_if_user_does_not_hold_the_role() {
            // --- given ---
            Long userId = 101L;
            Role operatorRole = role("ROLE_OPERATOR");
            User existingUser = user(userId, "Johnny Joestar", "jojo@gmail.com", operatorRole);


            willReturn(existingUser)
                    .given(userServiceTest)
                    .findUserById(userId);

            // --- when & then ---
            // Real private hasRole() runs and returns false, triggering ROLE_NOT_ASSIGNED
            BusinessException exception = assertThrows(
                    BusinessException.class,
                    () -> userServiceTest.removeRole(userId, "ROLE_ADMIN")
            );

            assertAll("Role not assigned exception",
                    () -> assertEquals(ErrorCode.ROLE_NOT_ASSIGNED, exception.getErrorCode()),
                    () -> assertTrue(exception.getMessage().contains("User does not have role ROLE_ADMIN"))
            );

            verify(userServiceTest, times(1)).findUserById(userId);
            verify(userServiceTest, times(1)).hasRole(existingUser, "ROLE_ADMIN");
            verify(userRepoTest, never()).save(any(User.class));
            verify(userMapperTest, never()).from_User_to_UserResponseDTO(any(User.class));
        }
    }


    // ************************************ findUserById ************************************
    @Nested
    class FindUserById {
        @Test
        void findUserById_should_find_user_by_id() {
            // --- given ---
            Long expectedUserId = 101L;
            Role operatorRole = role("ROLE_OPERATOR");
            User expectedUser = user(expectedUserId, "John", "John@gmail.com", operatorRole);

            given(userRepoTest.findById(expectedUserId))
                    .willReturn(Optional.of(expectedUser));

            // --- when ---
            User actualUser = userServiceTest.findUserById(expectedUserId);

            // --- then ---
            assertNotNull(actualUser);
            assertAll("Found user fields",
                    () -> assertEquals(expectedUserId, actualUser.getUserId()),
                    () -> assertEquals(expectedUser.getEmail(), actualUser.getEmail()),
                    () -> assertEquals(expectedUser.getName(), actualUser.getName()),
                    () -> assertEquals(expectedUser.getAuthorities(), actualUser.getAuthorities())
            );

            verify(userRepoTest, times(1)).findById(expectedUserId);
        }


        @Test
        void findUserById_should_throw_BusinessException_if_user_id_not_found() {
            // --- given ---
            Long nonExistentUserId = 1L;

            // Return empty Optional to simulate no matching record in the database
            given(userRepoTest.findById(nonExistentUserId))
                    .willReturn(Optional.empty());

            // --- when & then ---
            // Verify findUserById throws BusinessException and includes the user id in the message
            BusinessException exception = assertThrows(
                    BusinessException.class,
                    () -> userServiceTest.findUserById(nonExistentUserId)
            );

            assertAll("BusinessException details",
                    () -> assertEquals(ErrorCode.USER_NOT_FOUND, exception.getErrorCode()),
                    () -> assertTrue(exception.getMessage().contains("User not found with id " + nonExistentUserId))
            );
            verify(userRepoTest, times(1)).findById(nonExistentUserId);
        }
    }

    // ************************************ hasRole ************************************
    @Nested
    class HasRole {
        @Test
        void hasRole_should_return_true_when_user_has_the_role() {
            // --- given ---
            Role operatorRole = role("ROLE_OPERATOR");
            Role adminRole = role("ROLE_ADMIN");
            User targetUser = user(101L, "Johnny Joestar", "jojo@gmail.com", operatorRole, adminRole);

            // --- when ---
            boolean result = userServiceTest.hasRole(targetUser, "ROLE_ADMIN");

            // --- then ---
            assertTrue(result);
        }

        @Test
        void hasRole_should_return_false_when_user_does_not_have_the_role() {
            // --- given ---
            Role operatorRole = role("ROLE_OPERATOR");
            User targetUser = user(101L, "Johnny Joestar", "jojo@gmail.com", operatorRole);

            // --- when ---
            boolean result = userServiceTest.hasRole(targetUser, "ROLE_ADMIN");

            // --- then ---
            assertFalse(result);
        }

        @Test
        void hasRole_should_return_false_when_user_has_no_roles() {
            // --- given ---
            User targetUser = user(101L, "Johnny Joestar", "jojo@gmail.com");

            // --- when ---
            boolean result = userServiceTest.hasRole(targetUser, "ROLE_OPERATOR");

            // --- then ---
            assertFalse(result);
        }
    }

}
