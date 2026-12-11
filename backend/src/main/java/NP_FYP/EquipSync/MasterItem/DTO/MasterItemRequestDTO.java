package NP_FYP.EquipSync.MasterItem.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record MasterItemRequestDTO(
        @NotBlank(message = "code cannot be empty.")
        String code,

        @NotBlank(message = "itemName cannot be empty.")
        String itemName,

        @NotBlank(message = "itemType cannot be empty.")
        @Pattern(regexp = "^(PHA|Supply|Media)$", message = "itemType must be PHA, Supply, or Media")
        String itemType,

        @NotBlank(message = "family cannot be empty.")
        String family,

        String color,
        String inkType,
        String image
) {
}

