package NP_FYP.EquipSync.user.service;

import NP_FYP.EquipSync.Role.Role;
import NP_FYP.EquipSync.Role.repo.RoleRepository;
import NP_FYP.EquipSync.Role.service.RoleService;
import NP_FYP.EquipSync.common.exception.BusinessException;
import NP_FYP.EquipSync.common.exception.ErrorCode;
import NP_FYP.EquipSync.user.DTO.UserResponseDTO;
import NP_FYP.EquipSync.user.User;
import NP_FYP.EquipSync.user.mapper.UserMapper;
import NP_FYP.EquipSync.user.repo.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepo;
    private final RoleService roleService;
    private final UserMapper userMapper;
    //private final RoleRepository roleRepository;

    public User registerUser(String name, String email) {
        // ROLE_OPERATOR is the default role
        final Role defaultUserRole = this.roleService.findRoleByName("ROLE_OPERATOR");

        final Set<Role> rolesToCreated = new HashSet<>();

        rolesToCreated.add(defaultUserRole);

        // If no users exist yet in the database, also grant ROLE_ADMIN to bootstrap the first admin
        final long totalUser = this.userRepo.count();
        if (totalUser == 0L) {
            final Role adminRole = this.roleService.findRoleByName("ROLE_ADMIN");
            rolesToCreated.add(adminRole);
        }

        // Create and persist the new user with the assigned roles
        return this.userRepo.save(User.builder()
                .name(name)
                .email(email)
                .roles(rolesToCreated)
                .build());
    }


    public UserResponseDTO getCurrentUser(String userEmail) {
        User currentUser = this.getByEmail(userEmail);
        return this.userMapper.from_User_to_UserResponseDTO(currentUser);
    }


    public User getByEmail(String userEmail) throws UsernameNotFoundException {
        return this.userRepo.findByEmailIgnoreCase(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + userEmail));
    }


    public List<UserResponseDTO> findAll()  {
        List<User> users = this.userRepo.findAll();
        return users.stream()
                .map(this.userMapper::from_User_to_UserResponseDTO)
                .collect(Collectors.toList());
    }


    // assign role
    @Transactional
    public UserResponseDTO addRole(Long userId, String roleName) {

        // get target user id
        User targetUser = this.findUserById(userId);

        // check if the role exist
        Role role = this.roleService.findRoleByName(roleName);

        // check if a role the user already holds returns HTTP 409 Conflict
        if (this.hasRole(targetUser, roleName)) {
            throw new BusinessException(ErrorCode.ROLE_ALREADY_ASSIGNED, roleName);
        }

        // add the role to user's role list
        targetUser.getRoles().add(role);
        // save the latest user data to db
        User updatedUserInfo = this.userRepo.save(targetUser);

        return this.userMapper.from_User_to_UserResponseDTO(updatedUserInfo);
    }


    // remove role
    @Transactional
    public UserResponseDTO removeRole(Long userId, String roleName) {
        User targetUser = this.findUserById(userId);

        // check if the role bas been assigned to the user
        if (!this.hasRole(targetUser, roleName)) {
            throw new BusinessException(ErrorCode.ROLE_NOT_ASSIGNED, roleName);
        }

        // Ensure at least one ROLE_ADMIN remains in the system after removal
        if (roleName.equals("ROLE_ADMIN")) {
            int adminCount = this.userRepo.countByRoles_Name("ROLE_ADMIN");
            if (adminCount <= 1) {
                throw new BusinessException(ErrorCode.LAST_ADMIN_CANNOT_BE_REMOVED);
            }
        }

        // Ensure ROLE_OPERATOR is not removed
        if(roleName.equals("ROLE_OPERATOR")) {
            throw new BusinessException(ErrorCode.ROLE_OPERATOR_CANNOT_BE_REMOVED);
        }

        // Find and remove the matching role from the user's set
        targetUser.getRoles().removeIf(role -> role.getName().equals(roleName));

        User updatedUserInfo = this.userRepo.save(targetUser);
        return this.userMapper.from_User_to_UserResponseDTO(updatedUserInfo);
    }


    // helper methods
    public User findUserById(Long userId) {
        return this.userRepo.findById(userId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.USER_NOT_FOUND,userId));
    }


    public boolean hasRole(final User user, final String roleName) {
        return user.getRoles().stream()
                .anyMatch(role -> roleName.equals(role.getName()));
    }
}
