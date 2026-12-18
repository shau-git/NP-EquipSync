package NP_FYP.EquipSync.team.integration;

import NP_FYP.EquipSync.Role.Role;
import NP_FYP.EquipSync.Role.repo.RoleRepository;
import NP_FYP.EquipSync.common.exception.BusinessException;
import NP_FYP.EquipSync.common.exception.ErrorCode;
import NP_FYP.EquipSync.team.DTO.TeamMemberRequestDTO;
import NP_FYP.EquipSync.team.DTO.TeamRequestDTO;
import NP_FYP.EquipSync.team.Team;
import NP_FYP.EquipSync.team.repo.TeamRepository;
import NP_FYP.EquipSync.user.User;
import NP_FYP.EquipSync.user.repo.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;

import static NP_FYP.EquipSync.TestFixtures.*;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class TeamControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private JsonMapper objectMapper;

    private Role engineerRole;
    private Role operatorRole;

    private User engineerUser;
    private User operatorUser_1;
    private User operatorUser_2;

    private Team existingTeam_1;
    private Team existingTeam_2;

    @BeforeEach
    void setUp() {
        engineerRole = roleRepository.findByName("ROLE_ENGINEER")
                .orElseGet(() -> roleRepository.save(role("ROLE_ENGINEER")));

        operatorRole = roleRepository.findByName("ROLE_OPERATOR")
                .orElseGet(() -> roleRepository.save(role("ROLE_OPERATOR")));

        engineerUser = userRepository.findByEmailIgnoreCase("sj.dev.np@gmail.com")
                .orElseGet(() -> userRepository.save(user(null, "SJ-DEV", "sj.dev.np@gmail.com", operatorRole, engineerRole)));

        operatorUser_1 = userRepository.findByEmailIgnoreCase("jojo@gmail.com")
                .orElseGet(() -> userRepository.save(user(null, "Johnny Joestar", "jojo@gmail.com", operatorRole)));

        operatorUser_2 = userRepository.findByEmailIgnoreCase("gyro@gmail.com")
                .orElseGet(() -> userRepository.save(user(null, "Gyro Zeppeli", "gyro@gmail.com", operatorRole)));

        // Create a baseline team via service/fixture setup or save directly

        // baseline team 1
        existingTeam_1 = teamRepository.findByName("Team A")
                .orElseThrow(() -> new BusinessException(ErrorCode.TEAM_NAME_NOT_FOUND, "Team A"));

        // baseline team 2
        existingTeam_2 = teamRepository.findByName("Team B")
                .orElseThrow(() -> new BusinessException(ErrorCode.TEAM_NAME_NOT_FOUND, "Team B"));
    }


    // ************************************ getAllTeams ************************************
    // --- GET /api/team/getAllTeams ---
    @Nested
    class GetAllTeams {

        @Test
        @WithMockUser(username = "gyro@gmail.com")
        void getAllTeams_whenAuthenticated_returnsTeamsSortedByName() throws Exception {
            mockMvc.perform(get("/api/team/getAllTeams")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    // Confirm exact DTO field names in TeamResponseDTO (e.g., $.name / $.teamId)
                    .andExpect(jsonPath("$[0].name").value("Team A"))
                    .andExpect(jsonPath("$[1].name").value("Team B"));
        }


        @Test
        void getAllTeams_whenUnauthenticated_returnsUnauthorized() throws Exception {
            mockMvc.perform(get("/api/team/getAllTeams"))
                    .andExpect(status().isUnauthorized());
        }
    }

    // ************************************ getYourTeam ************************************
    // --- GET /api/team/getYourTeam ---
    @Nested
    class GetYourTeam {
        @Test
        @WithMockUser(username = "jojo@gmail.com")
        void getYourTeam_whenAuthenticated_returnsTeamsSortedByName() throws Exception {
            mockMvc.perform(get("/api/team/getYourTeam")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    // Confirm exact DTO field names in TeamResponseDTO (e.g., $.name / $.teamId)
                    .andExpect(jsonPath("$[0].name").value("Team A"));
        }

        @Test
        @WithMockUser(username = "diego@gmail.com")
        void getYourTeam_whenUserNotJoining_any_team_returnsEmptyList() throws Exception {
            mockMvc.perform(get("/api/team/getYourTeam")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }
    }

    // ************************************ createTeam ************************************
    // --- POST /api/team ---
    @Nested
    class CreateTeam {

        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles="ENGINEER")
        void createTeam_asEngineer_createsTeamAndReturnsCreated() throws Exception {
            TeamRequestDTO request = teamRequestDTO("Scout Regiment");
            mockMvc.perform(post("/api/team")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    // Confirm exact TeamActionResponseDTO structure (e.g., $.team.name, $.message)
                    .andExpect(jsonPath("$.team.name").value("Scout Regiment"))
                    .andExpect(jsonPath("$.message").value("Scout Regiment created!"));
        }


        @Test
        @WithMockUser(username = "jojo@gmail.com")
        void createTeam_asNonEngineer_returnsForbidden() throws Exception {
            TeamRequestDTO request = teamRequestDTO("Scout Regiment");

            mockMvc.perform(post("/api/team")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(jsonPath("$.message").value("Access denied: only users with Engineer can perform this action"))
                    .andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
        }

        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com",  roles="ENGINEER")
        void createTeam_whenDuplicateName_returnsConflict() throws Exception {
            TeamRequestDTO request = teamRequestDTO("Team A");

            mockMvc.perform(post("/api/team")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    // Confirm HTTP status mapped for ErrorCode.TEAM_NAME_ALREADY_EXISTS in your handler
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").value("Team already exists with name: Team A"))
                    .andExpect(jsonPath("$.code").value("TEAM_NAME_ALREADY_EXISTS"));
        }

        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ENGINEER")
        void createTeam_whenMalformedJson_returnsBadRequest() throws Exception {
            String malformedJson = "{ \"name\": \"Scout Regiment\" ";

            mockMvc.perform(post("/api/team")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(malformedJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                    .andExpect(jsonPath("$.message").value("Field 'request body' has an invalid type or format"))
                    .andExpect(jsonPath("$.validationErrors").isEmpty());
        }

        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ENGINEER")
        void createTeam_whenEmptyBody_returnsBadRequest() throws Exception {
            mockMvc.perform(post("/api/team")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                    .andExpect(jsonPath("$.message").value("Field 'request body' has an invalid type or format"))
                    .andExpect(jsonPath("$.validationErrors").isEmpty());
        }

        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ENGINEER")
        void createTeam_whenNameIsBlank_returnsValidationFailed() throws Exception {
            String blankNameJson = """
                    {
                        "name": "   "
                    }
                    """;

            mockMvc.perform(post("/api/team")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(blankNameJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                    .andExpect(jsonPath("$.message").value("Validation failed"));
        }
    }

    // ************************************ addTeamMember ************************************
    // --- POST /api/team/{teamId}/member ---
    @Nested
    class AddTeamMember {

        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ENGINEER")
        void addTeamMember_asEngineer_addsMemberAndReturnsCreated() throws Exception {
            TeamMemberRequestDTO request = new TeamMemberRequestDTO(operatorUser_2.getUserId());

            mockMvc.perform(post("/api/team/{teamId}/member", existingTeam_2.getTeamId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.teamMember.active[*].email", hasItem(operatorUser_2.getEmail())))
                    .andExpect(jsonPath("$.teamMember.removed[*].email", not(hasItem(operatorUser_2.getEmail()))))
                    .andExpect(jsonPath("$.message").value("Member added to team successfully"));

        }

        @Test
        @WithMockUser(username = "gyro@gmail.com", roles = "OPERATOR")
        void addTeamMember_asNonEngineer_returnsForbidden() throws Exception {
            TeamMemberRequestDTO request = new TeamMemberRequestDTO(operatorUser_1.getUserId());

            mockMvc.perform(post("/api/team/{teamId}/member", existingTeam_1.getTeamId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ENGINEER")
        void addTeamMember_withNonPositiveTeamId_in_url_returnsBadRequest() throws Exception {
            TeamMemberRequestDTO request = new TeamMemberRequestDTO(operatorUser_1.getUserId());

            mockMvc.perform(post("/api/team/{teamId}/member", 0L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.validationErrors[0].field").value("teamId"))
                    .andExpect(jsonPath("$.validationErrors[0].code").value("Positive"))
                    .andExpect(jsonPath("$.validationErrors[0].message").value("teamId must be positive"));
        }

        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ENGINEER")
        void addTeamMember_whenProvide_NegativeUserId_on_reqBody_returnsValidationError() throws Exception {
            TeamMemberRequestDTO request = new TeamMemberRequestDTO(0L);

            mockMvc.perform(post("/api/team/{teamId}/member", existingTeam_1.getTeamId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                    .andExpect(jsonPath("$.validationErrors[0].field").value("userId"))
                    .andExpect(jsonPath("$.validationErrors[0].code").value("Positive"))
                    .andExpect(jsonPath("$.validationErrors[0].message").value("userId must be positive"));
        }

        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ENGINEER")
        void addTeamMember_whenProvide_notFoundUserId_on_reqBody_returnsNotFoundError() throws Exception {
            TeamMemberRequestDTO request = new TeamMemberRequestDTO(100L);

            mockMvc.perform(post("/api/team/{teamId}/member", existingTeam_1.getTeamId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("User not found with id 100" ))
                    .andExpect(jsonPath("$.code").value("USER_NOT_FOUND"));
        }

        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ENGINEER")
        void addTeamMember_whenProvide_notFoundTeamId_on_url_returnsNotFoundError() throws Exception {
            TeamMemberRequestDTO request = new TeamMemberRequestDTO(operatorUser_2.getUserId());

            mockMvc.perform(post("/api/team/{teamId}/member", 100L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Team not found with id 100"))
                    .andExpect(jsonPath("$.code").value("TEAM_ID_NOT_FOUND"));
        }

        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ENGINEER")
        void addTeamMember_whenBodyEmpty_returnsNotNullValidationError() throws Exception {
            String emptyJson = objectMapper.writeValueAsString(Map.of());

            mockMvc.perform(post("/api/team/{teamId}/member", existingTeam_1.getTeamId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(emptyJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                    .andExpect(jsonPath("$.validationErrors[0].field").value("userId"))
                    .andExpect(jsonPath("$.validationErrors[0].code").value("NotNull"))
                    .andExpect(jsonPath("$.validationErrors[0].message").value("userId is required"));
        }

        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ENGINEER")
        void addTeamMember_whenAlreadyActiveMember_returnsConflictOrBadRequest() throws Exception {
            TeamMemberRequestDTO request = new TeamMemberRequestDTO(operatorUser_1.getUserId());

            mockMvc.perform(post("/api/team/{teamId}/member", existingTeam_1.getTeamId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    // Confirm HTTP status mapped for ErrorCode.TEAM_MEMBER_ALREADY_EXISTS
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").value("User " + operatorUser_1.getEmail() + " (user_id: " + operatorUser_1.getUserId() +") already exists in Team " + existingTeam_1.getName() +" (team_id: "+ existingTeam_1.getTeamId() + ")"))
                    .andExpect(jsonPath("$.code").value("TEAM_MEMBER_ALREADY_EXISTS"));
        }

    }


    // ************************************ removeTeamMember ************************************
    // --- DELETE /api/team/{teamId}/member ---
    @Nested
    class RemoveTeamMember {
        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ENGINEER")
        void removeTeamMember_asEngineer_removesMemberAndReturnsOk() throws Exception {
            TeamMemberRequestDTO addRequest = new TeamMemberRequestDTO(operatorUser_1.getUserId());

            mockMvc.perform(delete("/api/team/{teamId}/member", existingTeam_1.getTeamId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(addRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.teamMember.removed[*].email", hasItem(operatorUser_1.getEmail())))
                    .andExpect(jsonPath("$.teamMember.active[*].email", not(hasItem(operatorUser_1.getEmail()))))
                    .andExpect(jsonPath("$.message").value("Member removed from team successfully"));
        }

        @Test
        @WithMockUser(username = "jojo@gmail.com", roles = "OPERATOR")
        void removeTeamMember_asNonEngineer_returnsForbidden() throws Exception {
            TeamMemberRequestDTO request = new TeamMemberRequestDTO(engineerUser.getUserId());

            mockMvc.perform(delete("/api/team/{teamId}/member", existingTeam_1.getTeamId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }

        // // // //
        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ENGINEER")
        void removeTeamMember_withNonPositiveTeamId_returnsBadRequest() throws Exception {
            TeamMemberRequestDTO request = new TeamMemberRequestDTO(operatorUser_1.getUserId());

            mockMvc.perform(delete("/api/team/{teamId}/member", 0L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                    .andExpect(jsonPath("$.validationErrors[0].field").value("teamId"))
                    .andExpect(jsonPath("$.validationErrors[0].code").value("Positive"))
                    .andExpect(jsonPath("$.validationErrors[0].message").value("teamId must be positive"));
        }


        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ENGINEER")
        void removeTeamMember_whenMemberNotInTeam_returnsNotFoundOrBadRequest() throws Exception {
            TeamMemberRequestDTO request = new TeamMemberRequestDTO(operatorUser_2.getUserId());

            mockMvc.perform(delete("/api/team/{teamId}/member", existingTeam_2.getTeamId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    // Confirm HTTP status mapped for ErrorCode.TEAM_MEMBER_NOT_EXISTS
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value(operatorUser_2.getEmail() + " (user_id: "+ operatorUser_2.getUserId() + ") is not in Team " + existingTeam_2.getName()))
                    .andExpect(jsonPath("$.code").value("TEAM_MEMBER_NOT_EXISTS"));
        }

        @Test
        @WithMockUser(username = "sj.dev.np@gmail.com", roles = "ENGINEER")
        void removeTeamMember_whenBodyEmpty_returnsNotNullValidationError() throws Exception {
            String emptyJson = objectMapper.writeValueAsString(Map.of());

            mockMvc.perform(delete("/api/team/{teamId}/member", existingTeam_2.getTeamId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(emptyJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                    .andExpect(jsonPath("$.validationErrors[0].field").value("userId"))
                    .andExpect(jsonPath("$.validationErrors[0].code").value("NotNull"))
                    .andExpect(jsonPath("$.validationErrors[0].message").value("userId is required"));
        }
    }
}
