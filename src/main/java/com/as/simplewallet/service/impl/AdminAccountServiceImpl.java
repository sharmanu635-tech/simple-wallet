package com.as.simplewallet.service.impl;

import com.as.simplewallet.config.LockoutProperties;
import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.enums.AdminRoleEnums;
import com.as.simplewallet.enums.UserRoleEnums;
import com.as.simplewallet.enums.UserStatusEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.mapper.AdminMapper;
import com.as.simplewallet.payload.response.AdminUserResponseDTO;
import com.as.simplewallet.payload.request.AssignRoleRequestDTO;
import com.as.simplewallet.payload.request.CreateAdminRequestDTO;
import com.as.simplewallet.repository.UserRepository;
import com.as.simplewallet.service.AdminAccountService;
import com.as.simplewallet.service.PasswordService;
import com.as.simplewallet.util.GenericExceptions;
import com.as.simplewallet.util.MaskUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminAccountServiceImpl implements AdminAccountService {

    private final UserRepository userRepository;
    private final PasswordService passwordService;
    private final LockoutProperties lockoutProperties;
    private final AdminMapper adminMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminUserResponseDTO createAdmin(CreateAdminRequestDTO requestDTO) throws WalletException {
        if (requestDTO.getAdminRole() == AdminRoleEnums.SUPER_ADMIN) {
            throw GenericExceptions.superAdminRoleNotAllowed();
        }

        String mobileNumber = requestDTO.getMobileNumber().trim();
        String email = requestDTO.getEmail().trim().toLowerCase();

        if (userRepository.existsByMobileNumber(mobileNumber)) {
            throw GenericExceptions.mobileNumberAlreadyRegistered(mobileNumber);
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw GenericExceptions.emailAlreadyRegistered(email);
        }

        UserEntity admin = UserEntity.builder()
                .mobileNumber(mobileNumber)
                .email(email)
                .firstName(requestDTO.getFirstName().trim())
                .lastName(requestDTO.getLastName().trim())
                .role(UserRoleEnums.ADMIN)
                .adminRole(requestDTO.getAdminRole())
                .status(UserStatusEnums.ACTIVE)
                .remainingLoginAttempts(lockoutProperties.getMaxLoginAttempts())
                .build();

        UserEntity saved = passwordService.issueTemporaryPassword(admin);
        return adminMapper.toUserResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminUserResponseDTO> getAdmins() {
        return adminMapper.toUserResponseList(userRepository.findByRoleOrderByUserIdAsc(UserRoleEnums.ADMIN));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminUserResponseDTO assignRole(Integer userId, AssignRoleRequestDTO requestDTO)
            throws WalletException {
        if (requestDTO.getAdminRole() == AdminRoleEnums.SUPER_ADMIN) {
            throw GenericExceptions.superAdminRoleNotAllowed();
        }

        // normal user and admin to be differentiated
        UserEntity admin = userRepository.findById(userId)
                .filter(user -> user.getRole() == UserRoleEnums.ADMIN)
                .orElseThrow(() -> GenericExceptions.adminNotFound(userId));

        // the role of the SUPER_ADMIN never changes
        if (admin.getAdminRole() == AdminRoleEnums.SUPER_ADMIN) {
            throw GenericExceptions.superAdminRoleNotAllowed();
        }

        admin.setAdminRole(requestDTO.getAdminRole());
        return adminMapper.toUserResponse(userRepository.save(admin));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(String callerMobileNumber, Integer userId) throws WalletException {
        UserEntity caller = userRepository.findByMobileNumber(callerMobileNumber)
                .orElseThrow(() -> GenericExceptions.userNotFound(MaskUtil.mobile(callerMobileNumber)));

        UserEntity target = userRepository.findById(userId)
                .orElseThrow(() -> GenericExceptions.userNotFound(userId));

        //whether the admin and the target user is same
        if (caller.getUserId().equals(target.getUserId())) {
            throw GenericExceptions.cannotResetOwnPassword();
        }

        // only SUPER_ADMIN can reset the password of another admin
        if (target.getRole() == UserRoleEnums.ADMIN && caller.getAdminRole() != AdminRoleEnums.SUPER_ADMIN) {
            throw GenericExceptions.noPermission();
        }

        passwordService.issueTemporaryPassword(target);
    }
}