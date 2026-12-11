package NP_FYP.EquipSync.user.DTO;


import lombok.Builder;

import java.util.Set;

@Builder
public record UserResponseDTO(
        Long userId,
        String name,
        String email,
        Set<String> roles
) {
}
