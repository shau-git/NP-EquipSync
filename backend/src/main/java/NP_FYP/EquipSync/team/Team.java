package NP_FYP.EquipSync.team;

import NP_FYP.EquipSync.common.entity.AuditableBaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.util.HashSet;
import java.util.Set;

@Slf4j
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "teams")
public class Team extends AuditableBaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "team_id")
    private Long teamId;

    @Column(nullable = false, unique = true)
    private String name;

    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TeamMember> members = new HashSet<>();

    // Helper method to keep both sides of the relationship in sync
    public void addMember(TeamMember membership) {
        if (this.members == null) {
            this.members = new HashSet<>();
        }
        members.add(membership);
        membership.setTeam(this);
    }
}
