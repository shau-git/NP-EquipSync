package NP_FYP.EquipSync.user.integration;

import NP_FYP.EquipSync.Role.DTO.RoleRequestDTO;
import NP_FYP.EquipSync.Role.Role;
import NP_FYP.EquipSync.Role.repo.RoleRepository;
import NP_FYP.EquipSync.user.User;
import NP_FYP.EquipSync.user.repo.UserRepository;
import org.junit.jupiter.api.Nested;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static NP_FYP.EquipSync.TestFixtures.*;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class UserControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private JsonMapper objectMapper;

    private Role operatorRole;
    private Role adminRole;
    private Role engineerRole;
    private Role ovenManagerRole;

    private User testUser;
    private User adminEngr;
    private User ovenManager;

    @BeforeEach
    void setUp() {
        operatorRole = roleRepository.findByName("ROLE_OPERATOR")
                .orElseGet(() -> roleRepository.save(role("ROLE_OPERATOR")));

        adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(role("ROLE_ADMIN")));

        engineerRole = roleRepository.findByName("ROLE_ENGINEER")
                .orElseGet(() -> roleRepository.save(role("ROLE_ENGINEER")));

        ovenManagerRole = roleRepository.findByName("ROLE_OVEN_MANAGER")
                .orElseGet(() -> roleRepository.save(role("ROLE_OVEN_MANAGER")));


        testUser = userRepository.findByEmailIgnoreCase("jojo@gmail.com")
                .orElseGet(() -> userRepository.save(user(null, "Johnny Joestar", "jojo@gmail.com", operatorRole)));

        ovenManager = userRepository.findByEmailIgnoreCase("np.fsd.equipsync@gmail.com")
                .orElseGet(() -> userRepository.save(user(null, "NP-FSD", "np.fsd.equipsync@gmail.com", operatorRole, ovenManagerRole)));

        adminEngr = userRepository.findByEmailIgnoreCase("sj.dev.np@gmail.com")
                .orElseGet(() -> userRepository.save(user(null, "SJ-DEV", "sj.dev.np@gmail.com", operatorRole, adminRole, engineerRole)));

    }

    // ************************************ getCurrentUser ************************************
    // --- GET /api/user/currentUser ---
    @Nested
    class getCurrentUser {
        @Test
        // username = "eren@gmail.com" Sets the authenticated principal's username/name in the test's SecurityContext
        // roles = "OPERATOR": Grants the authority "ROLE_OPERATOR" (Spring Security automatically prepends "ROLE_" when you use roles = ..., as opposed to authorities = ... which uses exact strings).
        @WithMockUser(username = "np.fsd.equipsync@gmail.com")
        void getCurrentUser_whenAuthenticated_returnsUserDetails() throws Exception {
            mockMvc.perform(get("/api/user/currentUser")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.userId").value(ovenManager.getUserId()))
                    .andExpect(jsonPath("$.name").value("NP-FSD"))
                    .andExpect(jsonPath("$.email").value("np.fsd.equipsync@gmail.com"))
                    .andExpect(jsonPath("$.roles", hasItems("ROLE_OPERATOR", "ROLE_OVEN_MANAGER")));
        }

        @Test
        void getCurrentUser_whenUnauthenticated_returnsUnauthorized() throws Exception {
            mockMvc.perform(get("/api/user/currentUser"))
                    .andExpect(status().isUnauthorized());
        }
    }


    // ************************************ findAllUser ************************************
    // --- GET /api/user/allUser ---
    @Nested
    class FindAllUser {
        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com")
        void findAllUser_whenAuthenticated_returnsAllUsers() throws Exception {
            mockMvc.perform(get("/api/user/allUser")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(5)))
                    .andExpect(jsonPath("$[*].email", hasItem("np.fsd.equipsync@gmail.com")))
                    .andExpect(jsonPath("$[*].email", hasItem("sj.dev.np@gmail.com")));
        }
    }


    // ************************************ addRole ************************************
    // --- POST /api/user/{userId}/roles ---
    @Nested
    class AddRole {
        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ADMIN")
        void addRole_asAdmin_assignsRoleAndReturnsCreated() throws Exception {
            RoleRequestDTO request = new RoleRequestDTO("role_oven_manager");

            mockMvc.perform(post("/api/user/{userId}/roles", testUser.getUserId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.userId").value(testUser.getUserId()))
                    .andExpect(jsonPath("$.name").value("Johnny Joestar"))
                    .andExpect(jsonPath("$.roles", hasItem("ROLE_OVEN_MANAGER")));
        }

        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ADMIN")
        void addRole_whenDuplicateName_returnsConflict() throws Exception {
            RoleRequestDTO request = new RoleRequestDTO("role_oven_manager");

            mockMvc.perform(post("/api/user/{userId}/roles", ovenManager.getUserId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").value("User already has role ROLE_OVEN_MANAGER"))
                    .andExpect(jsonPath("$.code").value("ROLE_ALREADY_ASSIGNED"));
        }

        @Test
        @WithMockUser(username = "operator@example.com", roles = "OPERATOR")
        void addRole_asNonAdmin_returnsForbidden() throws Exception {
            RoleRequestDTO request = new RoleRequestDTO("ROLE_ADMIN");

            mockMvc.perform(post("/api/user/{userId}/roles", testUser.getUserId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(username = "admin@example.com", roles = "ADMIN")
        void addRole_withNonPositiveUserId_returnsBadRequest() throws Exception {
            RoleRequestDTO request = new RoleRequestDTO("ROLE_ENGINEER");

            mockMvc.perform(post("/api/user/{userId}/roles", 0L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        // --- Malformed JSON syntax (HttpMessageNotReadableException) ---
        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ADMIN")
        void addRole_whenMalformedJson_returnsBadRequest() throws Exception {
            String malformedJson = "{ \"name\": \"ROLE_ENGINEER\" ";

            mockMvc.perform(post("/api/user/{userId}/roles", testUser.getUserId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(malformedJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                    .andExpect(jsonPath("$.message").value("Field 'request body' has an invalid type or format"))
                    .andExpect(jsonPath("$.validationErrors").isEmpty());
        }

        // --- Empty request body (HttpMessageNotReadableException) ---
        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ADMIN")
        void addRole_whenEmptyBody_returnsBadRequest() throws Exception {
            mockMvc.perform(post("/api/user/{userId}/roles", testUser.getUserId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                    .andExpect(jsonPath("$.message").value("Field 'request body' has an invalid type or format"))
                    .andExpect(jsonPath("$.validationErrors").isEmpty());
        }

        // ---  Wrong JSON field type, e.g., array instead of String (HttpMessageNotReadableException) ---
        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ADMIN")
        void addRole_whenNameHasWrongJsonType_returnsBadRequest() throws Exception {
            String wrongTypeJson = """
                {
                    "name": ["ROLE_ENGINEER"]
                }
                """;

            mockMvc.perform(post("/api/user/{userId}/roles", testUser.getUserId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(wrongTypeJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                    .andExpect(jsonPath("$.message").value("Field 'name' has an invalid type or format"))
                    .andExpect(jsonPath("$.validationErrors").isEmpty());
        }

        // --- 4. Blank/missing role name (@NotBlank -> MethodArgumentNotValidException) ---
        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ADMIN")
        void addRole_whenNameIsBlank_returnsNotBlankValidationError() throws Exception {
            String blankNameJson = """
                {
                    "name": "   "
                }
                """;

            mockMvc.perform(post("/api/user/{userId}/roles", testUser.getUserId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(blankNameJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                    .andExpect(jsonPath("$.message").value("Validation failed"))

                    // pattern and notBlank will be in random order, so cannot use index accessing (validationErrors[0] etc)
                    .andExpect(jsonPath("$.validationErrors[?(@.code == 'Pattern')].field").value("name"))
                    .andExpect(jsonPath("$.validationErrors[?(@.code == 'Pattern')].message")
                            .value("Invalid role. Allowed roles are: ROLE_ADMIN, ROLE_OPERATOR, ROLE_ENGINEER, ROLE_OVEN_MANAGER"))

                    .andExpect(jsonPath("$.validationErrors[?(@.code == 'NotBlank')].field").value("name"))
                    .andExpect(jsonPath("$.validationErrors[?(@.code == 'NotBlank')].message").value("Role is required"));
        }

        // --- Invalid role name (@Pattern -> MethodArgumentNotValidException) ---
        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ADMIN")
        void addRole_whenRoleNameInvalid_returnsPatternValidationError() throws Exception {
            String invalidRoleJson = """
                {
                    "name": "ROLE_SUPERUSER"
                }
                """;

            mockMvc.perform(post("/api/user/{userId}/roles", testUser.getUserId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidRoleJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                    .andExpect(jsonPath("$.message").value("Validation failed"))
                    .andExpect(jsonPath("$.validationErrors[0].field").value("name"))
                    .andExpect(jsonPath("$.validationErrors[0].code").value("Pattern"))
                    .andExpect(jsonPath("$.validationErrors[0].message")
                            .value("Invalid role. Allowed roles are: ROLE_ADMIN, ROLE_OPERATOR, ROLE_ENGINEER, ROLE_OVEN_MANAGER"));
        }
    }



    // ************************************ removeRole ************************************
    // --- DELETE /api/user/{userId}/roles ---
    @Nested
    class RemoveRole {
        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ADMIN")
        void removeRole_asAdmin_removesAssignedRoleAndReturnsOk() throws Exception {
            testUser.getRoles().add(engineerRole);
            userRepository.save(testUser);

            RoleRequestDTO request = new RoleRequestDTO("ROLE_ENGINEER");

            mockMvc.perform(delete("/api/user/{userId}/roles", testUser.getUserId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.userId").value(testUser.getUserId()))
                    .andExpect(jsonPath("$.roles", hasSize(1)))
                    .andExpect(jsonPath("$.roles", hasItem("ROLE_OPERATOR")));
        }

        @Test
        @WithMockUser(username = "operator@example.com", roles = "OPERATOR")
        void removeRole_asNonAdmin_returnsForbidden() throws Exception {
            RoleRequestDTO request = new RoleRequestDTO("ROLE_ENGINEER");

            mockMvc.perform(delete("/api/user/{userId}/roles", testUser.getUserId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }

        // --- bad-request validation on DELETE /{userId}/roles ---
        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ADMIN")
        void removeRole_whenRoleNameInvalid_returnsPatternValidationError() throws Exception {
            String invalidRoleJson = """
                {
                    "name": "INVALID_ROLE"
                }
                """;

            mockMvc.perform(delete("/api/user/{userId}/roles", testUser.getUserId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidRoleJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                    .andExpect(jsonPath("$.message").value("Validation failed"))
                    .andExpect(jsonPath("$.validationErrors[0].field").value("name"))
                    .andExpect(jsonPath("$.validationErrors[0].code").value("Pattern"));
        }

        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ADMIN")
        void removeRole_whenRequestBodyIsEmpty_returnsBadRequest() throws Exception {
            String emptyJson = objectMapper.writeValueAsString(Map.of());  // {}

            mockMvc.perform(delete("/api/user/{userId}/roles", testUser.getUserId()) // swap delete() for post() or patch() if your controller uses that
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(emptyJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").exists()) // match your @RestControllerAdvice error field
                    .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                    .andExpect(jsonPath("$.validationErrors[0].field").value("name"))
                    .andExpect(jsonPath("$.validationErrors[0].code").value("NotBlank"))
                    .andExpect(jsonPath("$.validationErrors[0].message").value("Role is required"));
        }

        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ADMIN")
        void removeRole_whenUserDoesNotHold_theRole_returnsBadRequest() throws Exception {
            RoleRequestDTO request = new RoleRequestDTO("role_admin");

            mockMvc.perform(delete("/api/user/{userId}/roles", testUser.getUserId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("User does not have role ROLE_ADMIN"))
                    .andExpect(jsonPath("$.code").value("ROLE_NOT_ASSIGNED"));
        }

        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ADMIN")
        void removeRole_whenRemove_operatorRole_returnsBadRequest() throws Exception {
            RoleRequestDTO request = new RoleRequestDTO("role_operator");

            mockMvc.perform(delete("/api/user/{userId}/roles", testUser.getUserId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Role operator cannot be removed."))
                    .andExpect(jsonPath("$.code").value("ROLE_OPERATOR_CANNOT_BE_REMOVED"));
        }

        @Test
        @WithMockUser(username = "admin@gmail.com", roles = "ADMIN")
        void removeRole_whenRemove_lastAdmin_returnsBadRequest() throws Exception {
            RoleRequestDTO request = new RoleRequestDTO("role_admin");

            mockMvc.perform(delete("/api/user/{userId}/roles", adminEngr.getUserId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Cannot remove the last administrator. The system must have at least one active administrator."))
                    .andExpect(jsonPath("$.code").value("LAST_ADMIN_CANNOT_BE_REMOVED"));
        }
    }
}
