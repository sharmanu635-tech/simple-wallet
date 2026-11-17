package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.TransactionLimitEntity;
import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.entity.WalletEntity;
import com.as.simplewallet.enums.TransactionTypeEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.LimitInfoResponseDTO;
import com.as.simplewallet.payload.response.ReceiverLookupResponseDTO;
import com.as.simplewallet.payload.request.SendMoneyRequestDTO;
import com.as.simplewallet.payload.request.SendPreviewRequestDTO;
import com.as.simplewallet.payload.response.SendPreviewResponseDTO;
import com.as.simplewallet.payload.response.TransactionResponseDTO;
import com.as.simplewallet.repository.UserRepository;
import com.as.simplewallet.repository.WalletRepository;
import com.as.simplewallet.service.LimitService;
import com.as.simplewallet.service.PinService;
import com.as.simplewallet.service.TransferService;
import com.as.simplewallet.util.GenericExceptions;
import com.as.simplewallet.util.MaskUtil;
import com.as.simplewallet.util.MoneyUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TransferServiceImpl implements TransferService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final MoneyProcessor moneyProcessor;
    private final PinService pinService;
    private final LimitService limitService;

    // Not @Transactional: the PIN check must be saved on its own, before the money
    // transaction (which lives in MoneyProcessor) starts.
    @Override
    public TransactionResponseDTO sendMoney(String mobileNumber, SendMoneyRequestDTO requestDTO)
            throws WalletException {
        BigDecimal amount = MoneyUtil.normalize(requestDTO.getAmount());
        String receiverMobile = requestDTO.getReceiverMobileNumber().trim();
        String remarks = MoneyUtil.cleanRemarks(requestDTO.getRemarks());

        pinService.verifyPin(mobileNumber, requestDTO.getPin());

        return moneyProcessor.send(mobileNumber, receiverMobile, amount, remarks);
    }

    @Override
    public SendPreviewResponseDTO previewSend(String mobileNumber, SendPreviewRequestDTO requestDTO)
            throws WalletException {
        BigDecimal amount = MoneyUtil.normalize(requestDTO.getAmount());
        return moneyProcessor.preview(mobileNumber, requestDTO.getReceiverMobileNumber().trim(), amount);
    }

    @Override
    public ReceiverLookupResponseDTO lookupReceiver(String mobileNumber, String receiverMobileNumber)
            throws WalletException {
        return moneyProcessor.lookupReceiver(mobileNumber, receiverMobileNumber.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LimitInfoResponseDTO> getMyLimits(String mobileNumber) throws WalletException {
        UserEntity user = userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> GenericExceptions.userNotFound(MaskUtil.mobile(mobileNumber)));
        Optional<WalletEntity> wallet = walletRepository.findByUser(user);

        // One total for money going out, because the daily and monthly limits cover transfers
        // and withdrawals together. A user without a wallet has used nothing.
        BigDecimal usedToday = wallet.map(limitService::sentToday).orElse(BigDecimal.ZERO);
        BigDecimal usedMonth = wallet.map(limitService::sentThisMonth).orElse(BigDecimal.ZERO);

        List<LimitInfoResponseDTO> limits = new ArrayList<>();
        for (TransactionTypeEnums type : List.of(TransactionTypeEnums.TRANSFER,
                TransactionTypeEnums.WITHDRAWAL)) {
            TransactionLimitEntity limit = limitService.getLimit(type);

            limits.add(LimitInfoResponseDTO.builder()
                    .type(type)
                    .minAmount(limit.getMinAmount())
                    .maxAmount(limit.getMaxAmount())
                    .dailyLimit(limit.getDailyLimit())
                    .dailyUsed(usedToday)
                    .dailyRemaining(limit.getDailyLimit().subtract(usedToday).max(BigDecimal.ZERO))
                    .monthlyLimit(limit.getMonthlyLimit())
                    .monthlyUsed(usedMonth)
                    .monthlyRemaining(limit.getMonthlyLimit().subtract(usedMonth).max(BigDecimal.ZERO))
                    .build());
        }
        return limits;
    }
}