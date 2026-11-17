package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.entity.WalletEntity;
import com.as.simplewallet.enums.UserRoleEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.mapper.UserMapper;
import com.as.simplewallet.payload.response.ProfileResponseDTO;
import com.as.simplewallet.repository.UserRepository;
import com.as.simplewallet.repository.WalletRepository;
import com.as.simplewallet.service.ProfileService;
import com.as.simplewallet.util.GenericExceptions;
import com.as.simplewallet.util.MaskUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public ProfileResponseDTO getMyProfile(String mobileNumber) throws WalletException {
        UserEntity user = userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> GenericExceptions.userNotFound(MaskUtil.mobile(mobileNumber)));

        ProfileResponseDTO profile = userMapper.toProfile(user);

        // only a normal user has a wallet, and so reward points. A user without a wallet yet
        // has 0 points.
        if (user.getRole() == UserRoleEnums.USER) {
            int points = walletRepository.findByUser(user)
                    .map(WalletEntity::getRewardPoints)
                    .orElse(0);
            profile.setRewardPoints(points);
        }
        return profile;
    }
}