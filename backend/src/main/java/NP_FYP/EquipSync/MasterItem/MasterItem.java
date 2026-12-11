package NP_FYP.EquipSync.MasterItem;

import NP_FYP.EquipSync.common.entity.AuditableBaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "master_items")
public class MasterItem extends AuditableBaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private Long itemId;

    @Column(nullable = false)
    private String code;

    @Column(nullable = false)
    private String itemName;

    // Ensures the value can ONLY be one of these exact words
    @Pattern(regexp = "^(PHA|Supply|Media)$", message = "itemType must be PHA, Supply, or Media")
    @Column(nullable = false)
    private String itemType;

    // Mow, Freddie, EastLake, Moby ...
    @Column(nullable = false)
    private String family;

    private String color; // Cyan, Magenta , Black...

    private String inkType;

    private String image;
}
