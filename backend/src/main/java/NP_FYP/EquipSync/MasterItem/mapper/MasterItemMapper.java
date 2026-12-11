package NP_FYP.EquipSync.MasterItem.mapper;

import NP_FYP.EquipSync.MasterItem.DTO.MasterItemActionResponseDTO;
import NP_FYP.EquipSync.MasterItem.DTO.MasterItemRequestDTO;
import NP_FYP.EquipSync.MasterItem.DTO.MasterItemResponseDTO;
import NP_FYP.EquipSync.MasterItem.MasterItem;
import org.springframework.stereotype.Service;

@Service
public class MasterItemMapper {

    public MasterItemActionResponseDTO toMasterItemActionResponseDTO(MasterItem masterItem, String message) {
        return MasterItemActionResponseDTO.builder()
                .masterItem(this.from_MasterItem_to_MasterItemResponseDTO(masterItem))
                .message(message)
                .build();
    }

    public MasterItem from_MasterItemRequestDTO_to_MasterItem(MasterItemRequestDTO dto, String imageUrl) {
        return MasterItem.builder()
                .code(dto.code().toUpperCase().trim())
                .itemName(dto.itemName())
                .itemType(dto.itemType())
                .family(dto.family())
                .color(dto.color())
                .inkType(dto.inkType())
                .image(imageUrl)
                .build();
    }

    public MasterItemResponseDTO from_MasterItem_to_MasterItemResponseDTO(MasterItem masterItem) {
        return MasterItemResponseDTO.builder()
                .itemId(masterItem.getItemId())
                .code(masterItem.getCode())
                .itemName(masterItem.getItemName())
                .itemType(masterItem.getItemType())
                .family(masterItem.getFamily())
                .color(masterItem.getColor())
                .inkType(masterItem.getInkType())
                .image(masterItem.getImage())
                .createdDate(masterItem.getCreatedDate())
                .createdBy(masterItem.getCreatedBy())
                .lastModifiedDate(masterItem.getLastModifiedDate())
                .lastModifiedBy(masterItem.getLastModifiedBy())
                .build();
    }

    public void updateEntityFromDTO(MasterItem target, MasterItemRequestDTO dto, String imageUrl) {
        target.setCode(normalizeCode(dto.code()));
        target.setItemName(dto.itemName());
        target.setItemType(dto.itemType());
        target.setFamily(dto.family());
        target.setColor(dto.color());
        target.setInkType(dto.inkType());
        target.setImage(imageUrl);
    }

    // Trims and uppercases item code
    public static String normalizeCode(String code) {
        return code == null ? null : code.trim().toUpperCase();
    }
}
