package NP_FYP.EquipSync.team.repo;

import NP_FYP.EquipSync.team.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {
    @Query("select count(m) > 0 from TeamMember m " +
            "where m.team.teamId = :teamId and m.user.userId = :userId and m.removed = false")
    boolean existsActiveMember(@Param("teamId") Long teamId, @Param("userId") Long userId);


    @Query("select m from TeamMember m " +
            "where m.team.teamId = :teamId and m.user.userId = :userId")
    Optional<TeamMember> findMember(@Param("teamId") Long teamId, @Param("userId") Long userId);
}
