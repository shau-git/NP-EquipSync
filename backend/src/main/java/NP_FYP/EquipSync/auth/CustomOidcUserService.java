package NP_FYP.EquipSync.auth;

import NP_FYP.EquipSync.Role.Role;
import NP_FYP.EquipSync.Role.repo.RoleRepository;
import NP_FYP.EquipSync.user.User;
import NP_FYP.EquipSync.user.repo.UserRepository;
import NP_FYP.EquipSync.user.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CustomOidcUserService implements OAuth2UserService<OidcUserRequest, OidcUser> {
    private final OidcUserService oidcUserService; // Need initialized manually, not via Spring DI
    private final RoleRepository roleRepo;
    private final UserRepository userRepo;
    private final UserService userService;

    // Manual constructor Injection
    public CustomOidcUserService(RoleRepository roleRepo, UserRepository userRepo, UserService userService) {
        this.oidcUserService = new OidcUserService(); // <-- Instantiate it manually here!
        this.roleRepo = roleRepo;
        this.userRepo = userRepo;
        this.userService = userService;
    }

    @Override
    public @Nullable OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {

        // handles entire authentication and verification handshake with Google
        // Once it successfully verifies everything on Google's end, it returns that user information packaged inside an OidcUser object.
        OidcUser oidcUser = this.oidcUserService.loadUser(userRequest);

        String name = oidcUser.getAttribute("name");
        String email = oidcUser.getAttribute("email");

        // Try to find the user by email. If they don't exist, lazily fetch the default role (ROLE_OPERATOR),
        // create the new user with that role, save them to the database, and return the result.
        User user = userRepo.findByEmailIgnoreCase(email)
                .orElseGet(() -> {
                    // This code ONLY runs if the user does NOT exist in the database
//                    final Role userRole = this.roleRepo.findByName("ROLE_OPERATOR")
//                            .orElseThrow(() -> new EntityNotFoundException("Role user does not exist"));
//
//                    return userRepo.save(User.builder()
//                            .name(name)
//                            .email(email)
//                            .roles(Set.of(userRole))
//                            .build());
                    return this.userService.registerUser(name, email);
                });

        log.info("User is {}, role is {}", user.getEmail(), user.getAuthorities());

        // 2. Convert the user's authorities into a Set<GrantedAuthority> required by the DefaultOidcUser constructor
        Set<GrantedAuthority> authorities = new HashSet<>(user.getAuthorities());


        return new DefaultOidcUser(
                authorities, // Example OP: ["ROLE_OPERATOR"]
                oidcUser.getIdToken(), // Original Google ID Token (representing the raw JWT ID token issued by Google.)
                oidcUser.getUserInfo() // Original Google User Info (email, name, picture) , this will return OidcUserInfo type
        );
    }
}
