package NP_FYP.EquipSync.team.repo;

import NP_FYP.EquipSync.team.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TeamRepository extends JpaRepository<Team, Long> {
    Optional<Team> findByName(String name);

    @Query("""
            SELECT DISTINCT tm.team
            FROM TeamMember tm
            WHERE tm.user.userId = :userId
              AND tm.removed = false
            """)
    List<Team> findActiveTeamsByUserId(@Param("userId") Long userId);
}
