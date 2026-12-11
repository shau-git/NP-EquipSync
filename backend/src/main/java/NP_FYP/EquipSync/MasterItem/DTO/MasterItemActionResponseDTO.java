package NP_FYP.EquipSync.MasterItem.DTO;

import lombok.Builder;

@Builder
public record MasterItemActionResponseDTO(
        MasterItemResponseDTO masterItem,
        String message
) {
}
