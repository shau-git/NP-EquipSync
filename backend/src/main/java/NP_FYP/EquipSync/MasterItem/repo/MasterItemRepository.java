package NP_FYP.EquipSync.MasterItem.repo;

import NP_FYP.EquipSync.MasterItem.MasterItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MasterItemRepository extends JpaRepository<MasterItem, Long> {
    //Optional<MasterItem> findByImageIgnoreCase(String image);

    Optional<MasterItem> findByItemId(Long itemId);

    boolean existsByCodeIgnoreCase(String code);

    // Checks if another row already uses `code` (excluding the item being updated)
    boolean existsByCodeIgnoreCaseAndItemIdNot(String code, Long itemId);
}
