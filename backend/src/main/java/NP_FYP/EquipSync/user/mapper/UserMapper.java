package NP_FYP.EquipSync.user.mapper;

import NP_FYP.EquipSync.Role.Role;
import NP_FYP.EquipSync.user.DTO.UserResponseDTO;
import NP_FYP.EquipSync.user.User;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class UserMapper {
    public UserResponseDTO from_User_to_UserResponseDTO(User user) {
        return UserResponseDTO.builder()
                .userId(user.getUserId())
                .name(user.getName())
                .email(user.getEmail())
                .roles(user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()))
                .build();
    }

}
