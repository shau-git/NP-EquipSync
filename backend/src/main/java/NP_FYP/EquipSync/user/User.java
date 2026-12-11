package NP_FYP.EquipSync.user;

import NP_FYP.EquipSync.Role.Role;
import NP_FYP.EquipSync.team.TeamMember;
import jakarta.persistence.*;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @ManyToMany(
            cascade = {CascadeType.MERGE},
            fetch = FetchType.EAGER
    )
    @JoinTable(
            name = "USERS_ROLES",
            joinColumns = {
                    @JoinColumn(name="user_id")
            },
            inverseJoinColumns = {
                    @JoinColumn(name = "role_id")
            }
    )
    @Builder.Default  // Add @Builder.Default above the field (this is for Set type only), otherwise Lombok’s @Builder ignores the = new HashSet<>() initializer and roles will be null for built users:
    private Set<Role> roles = new HashSet<>();


    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TeamMember> teamMembers = new HashSet<>();


    // this method will return list of roles that are assigned to the users, Collection is parent class of List, this is why you can use List
    public Collection<? extends GrantedAuthority> getAuthorities() {

        // checks if this.roles is null or empty. If it is, it returns an empty immutable list ([]).
        if (CollectionUtils.isEmpty(this.roles)) {
            return List.of();
        }

        // example return value : ["ROLE_ADMIN", "ROLE_OPERATOR]
        return this.roles.stream()
                // Takes your custom Role object (e.g., role.getName() -> "ROLE_ADMIN")
                // and wraps it in a SimpleGrantedAuthority object
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .toList();
    }

    // Helper method to keep both sides of the relationship in sync
    public void addTeamMember(TeamMember membership) {
        teamMembers.add(membership);
        membership.setUser(this);
    }


}
