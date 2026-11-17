package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.RewardPointHistoryEntity;
import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.entity.WalletEntity;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.mapper.RewardMapper;
import com.as.simplewallet.payload.response.PageResponseDTO;
import com.as.simplewallet.payload.response.RewardHistoryResponseDTO;
import com.as.simplewallet.payload.response.RewardSummaryResponseDTO;
import com.as.simplewallet.repository.RewardPointHistoryRepository;
import com.as.simplewallet.repository.UserRepository;
import com.as.simplewallet.repository.WalletRepository;
import com.as.simplewallet.service.RewardService;
import com.as.simplewallet.util.GenericExceptions;
import com.as.simplewallet.util.MaskUtil;
import com.as.simplewallet.util.PageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class RewardServiceImpl implements RewardService {

    private static final Map<String, String> SORTABLE_FIELDS = Map.of(
            "createdAt", "createdAt",
            "points", "points"
    );

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final RewardPointHistoryRepository historyRepository;
    private final RewardMapper rewardMapper;

    // Not read-only, because an older user without a wallet gets one on the first call.
    @Override
    @Transactional
    public RewardSummaryResponseDTO getSummary(String mobileNumber) throws WalletException {
        WalletEntity wallet = getOrCreateWallet(findUser(mobileNumber));

        int points = wallet.getRewardPoints() == null ? 0 : wallet.getRewardPoints();
        return RewardSummaryResponseDTO.builder().rewardPoints(points).build();
    }

    @Override
    @Transactional
    public PageResponseDTO<RewardHistoryResponseDTO> getHistory(
            String mobileNumber, int page, int size, String sortBy, String sortDir) throws WalletException {
        Pageable pageable = PageUtil.pageable(page, size, sortBy, sortDir, SORTABLE_FIELDS, "historyId");

        WalletEntity wallet = getOrCreateWallet(findUser(mobileNumber));
        Page<RewardPointHistoryEntity> result = historyRepository.findByWallet(wallet, pageable);

        return PageUtil.toResponse(result, rewardMapper.toHistoryResponseList(result.getContent()), sortBy);
    }

    private UserEntity findUser(String mobileNumber) throws WalletException {
        return userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> GenericExceptions.userNotFound(MaskUtil.mobile(mobileNumber)));
    }

    private WalletEntity getOrCreateWallet(UserEntity user) {
        return walletRepository.findByUser(user)
                .orElseGet(() -> walletRepository.save(WalletEntity.builder().user(user).build()));
    }
}