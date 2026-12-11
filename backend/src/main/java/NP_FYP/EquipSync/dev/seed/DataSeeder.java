package NP_FYP.EquipSync.dev.seed;

import NP_FYP.EquipSync.Role.Role;
import NP_FYP.EquipSync.Role.repo.RoleRepository;
import NP_FYP.EquipSync.user.User;
import NP_FYP.EquipSync.user.repo.UserRepository;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Component
@Profile("dev") // only runs when spring.profiles.active=dev
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final RoleRepository roleRepo;
    private final UserRepository userRepo;
    private final JsonMapper jsonMapper;

    record SeedUser(String name, String email, List<String> roles) {}
    record SeedData(List<String> roles, List<SeedUser> users) {}

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        try (InputStream in = new ClassPathResource("seed/seed-data.json").getInputStream()) {
            SeedData data = jsonMapper.readValue(in, SeedData.class);

            // --------------------------------------------- Role ---------------------------------------------
            // roles: create only the missing ones
            for (String roleName : data.roles()) {
                if (roleRepo.findByName(roleName).isEmpty()) {
                    System.out.println(roleName + " is not in Role DB ++++++++++++++++++++");
                    roleRepo.save(Role.builder().name(roleName).build());
                }

            }
            List<Role> rolesL = roleRepo.findAll();
            for (Role roleName : rolesL) {
                System.out.println(roleName.getName() + " {}{}{}{}{}{") ;
            }

            System.out.println("++_+_+_+____________??????????????????????");

           // --------------------------------------------- User ---------------------------------------------
            // users: create only the missing ones, then attach roles
            for (SeedUser su : data.users()) {
                if (userRepo.findByEmailIgnoreCase(su.email()).isPresent()) continue;

                Set<Role> roles = new HashSet<>();
                for (String roleName : su.roles()) {
                    System.out.println(roleName + " //////////////////////");
                    roles.add(roleRepo.findByName(roleName).orElseThrow());
                }
                userRepo.save(User.builder().name(su.name()).email(su.email()).roles(roles).build());
            }
            log.info("Seeding finished");


            // --------------------------------------------- Team & Team Member ---------------------------------------------
        }
    }
}
