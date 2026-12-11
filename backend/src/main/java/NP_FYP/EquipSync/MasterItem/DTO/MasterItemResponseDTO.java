package NP_FYP.EquipSync.MasterItem.DTO;


import lombok.Builder;

import java.time.LocalDate;

@Builder
public record MasterItemResponseDTO(
//        MasterItem masterItem
        Long itemId,
        String code,
        String itemName,
        String itemType,
        String family,
        String color,
        String inkType,
        String image,
        LocalDate createdDate,
        LocalDate lastModifiedDate,
        String createdBy,
        String lastModifiedBy
) {
}
