package NP_FYP.EquipSync.Role.service;

import NP_FYP.EquipSync.Role.Role;
import NP_FYP.EquipSync.Role.repo.RoleRepository;
import NP_FYP.EquipSync.common.exception.BusinessException;
import NP_FYP.EquipSync.common.exception.ErrorCode;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepo;

    public Role findRoleByName(String roleName) {
        return this.roleRepo.findByName(roleName)
                .orElseThrow(() -> new BusinessException(ErrorCode.ROLE_NOT_FOUND, roleName));
    }


}
