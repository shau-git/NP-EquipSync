package NP_FYP.EquipSync;

import NP_FYP.EquipSync.MasterItem.MasterItem;
import NP_FYP.EquipSync.Role.Role;
import NP_FYP.EquipSync.team.DTO.TeamRequestDTO;
import NP_FYP.EquipSync.team.Team;
import NP_FYP.EquipSync.team.TeamMember;
import NP_FYP.EquipSync.user.User;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public class TestFixtures {

    // --- Shared test helpers ---

    // ============================================= User =============================================
    public static User user(Long userId , String name, String email, Role... roles) {
        return User.builder()
                .userId(userId)
                .name(name)
                .email(email)
                .roles(new HashSet<>(Set.of(roles)))
                .teamMembers(new HashSet<>())
                .build();
    }

    // ============================================= Role =============================================
    public static Role role(String name) {
        return Role.builder().name(name).build();
    }


    // ============================================= Team =============================================
    public static Team team(Long teamId, String name, String createdByEmail, TeamMember... members) {
        Team team = Team.builder()
                .teamId(teamId)
                .name(name)
                .members(new HashSet<>())
                .build();
        team.setCreatedDate(LocalDate.of(2026, 12, 1));
        team.setLastModifiedDate(LocalDate.of(2026, 12, 5));
        team.setCreatedBy(createdByEmail);
        team.setLastModifiedBy(createdByEmail);

        // adding team member
        for (TeamMember member : members) {
            team.addMember(member);
        }
        return team;
    }

    public static TeamMember member(Long memberId, User user, Team team, boolean removed) {
        return TeamMember.builder()
                .memberId(memberId)
                .user(user)
                .team(team)
                .removed(removed)
                .build();
    }

    public static TeamRequestDTO teamRequestDTO(String name) {
        return TeamRequestDTO.builder()
                .name(name)
                .build();
    }

    // ============================================= MasterItem =============================================
    public static MasterItem masterItem(
            Long itemId,
            String code,
            String itemName,
            String itemType,
            String family,
            String color,
            String inkType,
            String image,
            String createdByEmail
    ) {
        MasterItem item = MasterItem.builder()
                .itemId(itemId)
                .code(code)
                .itemName(itemName)
                .itemType(itemType)
                .family(family)
                .color(color)
                .inkType(inkType)
                .image(image)
                .build();
        item.setCreatedDate(LocalDate.of(2026, 12, 1));
        item.setLastModifiedDate(LocalDate.of(2026, 12, 5));
        item.setCreatedBy(createdByEmail);
        item.setLastModifiedBy(createdByEmail);
        return item;
    }
}
