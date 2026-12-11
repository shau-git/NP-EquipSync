package NP_FYP.EquipSync.user.repo;

import NP_FYP.EquipSync.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);

    int countByRoles_Name(String name);
}
