package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.LedgerEntryEntity;
import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.entity.WalletEntity;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.mapper.StatementMapper;
import com.as.simplewallet.payload.response.DashboardResponseDTO;
import com.as.simplewallet.repository.LedgerEntryRepository;
import com.as.simplewallet.repository.UserRepository;
import com.as.simplewallet.repository.WalletRepository;
import com.as.simplewallet.service.DashboardService;
import com.as.simplewallet.service.UserCouponService;
import com.as.simplewallet.util.GenericExceptions;
import com.as.simplewallet.util.MaskUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final StatementMapper statementMapper;
    private final UserCouponService userCouponService;

    // Not read-only, because an older user without a wallet gets one on the first call.
    @Override
    @Transactional
    public DashboardResponseDTO getDashboard(String mobileNumber) throws WalletException {
        UserEntity user = userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> GenericExceptions.userNotFound(MaskUtil.mobile(mobileNumber)));
        WalletEntity wallet = getOrCreateWallet(user);

        List<LedgerEntryEntity> recent =
                ledgerEntryRepository.findTop5ByWalletOrderByCreatedAtDescLedgerIdDesc(wallet);

        return DashboardResponseDTO.builder()
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .mobileNumber(user.getMobileNumber())
                .balance(wallet.getBalance())
                .rewardPoints(wallet.getRewardPoints() == null ? 0 : wallet.getRewardPoints())
                .recentTransactions(statementMapper.toStatementEntries(recent))
                .availableCoupons(userCouponService.getAvailableCoupons())
                .build();
    }

    private WalletEntity getOrCreateWallet(UserEntity user) {
        return walletRepository.findByUser(user)
                .orElseGet(() -> walletRepository.save(WalletEntity.builder().user(user).build()));
    }
}