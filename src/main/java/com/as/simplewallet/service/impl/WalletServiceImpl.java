package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.entity.WalletEntity;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.mapper.WalletMapper;
import com.as.simplewallet.payload.request.LoadMoneyRequestDTO;
import com.as.simplewallet.payload.request.LowBalanceAlertRequestDTO;
import com.as.simplewallet.payload.response.TransactionResponseDTO;
import com.as.simplewallet.payload.response.WalletResponseDTO;
import com.as.simplewallet.repository.UserRepository;
import com.as.simplewallet.repository.WalletRepository;
import com.as.simplewallet.service.WalletService;
import com.as.simplewallet.util.GenericExceptions;
import com.as.simplewallet.util.MaskUtil;
import com.as.simplewallet.util.MoneyUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final MoneyProcessor moneyProcessor;
    private final WalletMapper walletMapper;

    // Not read-only, because an older user without a wallet gets one on the first call.
    @Override
    @Transactional
    public WalletResponseDTO getMyWallet(String mobileNumber) throws WalletException {
        UserEntity user = findUser(mobileNumber);
        return walletMapper.toWalletResponse(getOrCreateWallet(user));
    }

    @Override
    public TransactionResponseDTO loadMoney(String mobileNumber, LoadMoneyRequestDTO requestDTO)
            throws WalletException {
        BigDecimal amount = MoneyUtil.normalize(requestDTO.getAmount());
        String remarks = MoneyUtil.cleanRemarks(requestDTO.getRemarks());
        String couponCode = requestDTO.getCouponCode() == null || requestDTO.getCouponCode().isBlank()
                ? null : requestDTO.getCouponCode().trim().toUpperCase();

        return moneyProcessor.load(mobileNumber, amount, remarks, couponCode);
    }

    // The wallet is locked, so a payment at the same moment cannot overwrite the change.
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WalletResponseDTO setLowBalanceAlert(String mobileNumber, LowBalanceAlertRequestDTO requestDTO)
            throws WalletException {
        BigDecimal amount = MoneyUtil.normalize(requestDTO.getAmount());

        UserEntity user = findUser(mobileNumber);
        WalletEntity wallet = lockWallet(user);

        wallet.setLowBalanceThreshold(amount);
        // when the balance is already below the amount, the user knows, so no email is
        // sent now. The next alert goes out after the balance has been back above it.
        wallet.setLowBalanceAlertSent(wallet.getBalance().compareTo(amount) < 0);
        return walletMapper.toWalletResponse(walletRepository.save(wallet));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WalletResponseDTO clearLowBalanceAlert(String mobileNumber) throws WalletException {
        UserEntity user = findUser(mobileNumber);
        WalletEntity wallet = lockWallet(user);

        wallet.setLowBalanceThreshold(null);
        wallet.setLowBalanceAlertSent(false);
        return walletMapper.toWalletResponse(walletRepository.save(wallet));
    }

    // ---------- helpers ----------

    private UserEntity findUser(String mobileNumber) throws WalletException {
        return userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> GenericExceptions.userNotFound(MaskUtil.mobile(mobileNumber)));
    }

    private WalletEntity getOrCreateWallet(UserEntity user) {
        return walletRepository.findByUser(user)
                .orElseGet(() -> walletRepository.save(WalletEntity.builder().user(user).build()));
    }

    private WalletEntity lockWallet(UserEntity user) throws WalletException {
        Integer walletId = getOrCreateWallet(user).getWalletId();
        return walletRepository.findWithLockByWalletId(walletId)
                .orElseThrow(() -> GenericExceptions.walletNotFound(MaskUtil.mobile(user.getMobileNumber())));
    }
}