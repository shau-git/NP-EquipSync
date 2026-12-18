package NP_FYP.EquipSync.dev.seed;

import NP_FYP.EquipSync.Role.Role;
import NP_FYP.EquipSync.Role.repo.RoleRepository;
import NP_FYP.EquipSync.team.Team;
import NP_FYP.EquipSync.team.TeamMember;
import NP_FYP.EquipSync.team.repo.TeamRepository;
import NP_FYP.EquipSync.user.User;
import NP_FYP.EquipSync.user.repo.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;
import java.sql.Types;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Component
@Profile({"dev", "test"}) // NOT "test": integration tests build their own data
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final RoleRepository roleRepo;
    private final UserRepository userRepo;
    private final TeamRepository teamRepo;
    private final JsonMapper jsonMapper;
    private final JdbcTemplate jdbc;

    record SeedUser(String name, String email, List<String> roles) {}

    record SeedMember(String email, boolean removed) {}

    record SeedTeam(
            String name,
            LocalDate createdDate,
            String createdBy,
            LocalDate lastModifiedDate,
            String lastModifiedBy,
            List<SeedMember> members
    ) {}

    record SeedData(List<String> roles, List<SeedUser> users, List<SeedTeam> teams) {}

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        try (InputStream in = new ClassPathResource("seed/seed-data.json").getInputStream()) {
            SeedData data = jsonMapper.readValue(in, SeedData.class);

            // --------------------------------------------- Role ---------------------------------------------
            if (data.roles() != null) {
                for (String roleName : data.roles()) {
                    if (roleRepo.findByName(roleName).isEmpty()) {
                        roleRepo.save(Role.builder().name(roleName).build());
                    }
                }
            }

            // --------------------------------------------- User ---------------------------------------------
            if (data.users() != null) {
                for (SeedUser su : data.users()) {
                    if (userRepo.findByEmailIgnoreCase(su.email()).isPresent()) {
                        continue;
                    }

                    Set<Role> roles = new HashSet<>();
                    if (su.roles() != null) {
                        for (String roleName : su.roles()) {
                            Role role = roleRepo.findByName(roleName)
                                    .orElseThrow(() -> new IllegalStateException(
                                            "Seed role not found for user '" + su.email() + "': " + roleName
                                    ));
                            roles.add(role);
                        }
                    }

                    User user = User.builder()
                            .name(su.name())
                            .email(su.email())
                            .roles(roles)
                            .build();

                    userRepo.save(user);
                }
            }

            // --------------------------------------------- Team & Team Member ---------------------------------------------
            if (data.teams() != null) {
                for (SeedTeam st : data.teams()) {
                    // created_date and created_by are NOT NULL columns, so they must be in the JSON
                    if (st.createdDate() == null || st.createdBy() == null || st.createdBy().isBlank()) {
                        throw new IllegalStateException(
                                "Seed team '" + st.name() + "' must define createdDate and createdBy (columns are NOT NULL)"
                        );
                    }
                    // the insert needs an auditor; the final values are written by the UPDATE
                    runAs(st.createdBy(), () -> seedTeam(st));
                }
            }

            log.info("------------------------ Seeding finished ------------------------");
        }
    }

    private void seedTeam(SeedTeam st) {
        // skip teams that already exist
        if (teamRepo.findByName(st.name()).isPresent()) {
            return;
        }

        // new Team() (not the builder) keeps members = new HashSet<>()
        Team team = new Team();
        team.setName(st.name());

        if (st.members() != null) {
            for (SeedMember sm : st.members()) {
                User user = userRepo.findByEmailIgnoreCase(sm.email())
                        .orElseThrow(() -> new IllegalStateException(
                                "Seed user not found for team '" + st.name() + "': " + sm.email()
                        ));

                TeamMember membership = TeamMember.builder()
                        .user(user)
                        .removed(sm.removed())
                        .build();

                team.addMember(membership); // also sets membership.team
            }
        }

        // one save: inserts the team, cascades to the members, and flushes
        teamRepo.saveAndFlush(team);

        // auditing has filled the audit columns; overwrite them with the JSON values
        overrideAuditColumns(team.getTeamId(), st);
    }

    // Writes exactly what is in the JSON (null stays null)
    private void overrideAuditColumns(Long teamId, SeedTeam st) {
        jdbc.update(
                "UPDATE teams SET created_date = ?, created_by = ?, last_modified_date = ?, last_modified_by = ? WHERE team_id = ?",
                new Object[]{
                        toSqlDate(st.createdDate()),
                        st.createdBy(),
                        toSqlDate(st.lastModifiedDate()),
                        st.lastModifiedBy(),
                        teamId
                },
                new int[]{Types.DATE, Types.VARCHAR, Types.DATE, Types.VARCHAR, Types.BIGINT}
        );
    }

    private static java.sql.Date toSqlDate(LocalDate date) {
        return date == null ? null : java.sql.Date.valueOf(date);
    }

    // Puts the email in the security context so ApplicationAuditorAware
    // fills created_by on the initial insert, then clears it.
    private void runAs(String email, Runnable action) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        // 3-arg constructor creates an authenticated token; getName() returns the email
        context.setAuthentication(new UsernamePasswordAuthenticationToken(email, null, List.of()));
        SecurityContextHolder.setContext(context);
        try {
            action.run();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}