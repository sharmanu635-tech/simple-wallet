package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.entity.WithdrawalRequestEntity;
import com.as.simplewallet.enums.WithdrawalStatusEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.mapper.WithdrawalMapper;
import com.as.simplewallet.payload.response.PageResponseDTO;
import com.as.simplewallet.payload.request.WithdrawalPreviewRequestDTO;
import com.as.simplewallet.payload.response.WithdrawalPreviewResponseDTO;
import com.as.simplewallet.payload.request.WithdrawalRequestDTO;
import com.as.simplewallet.payload.response.WithdrawalResponseDTO;
import com.as.simplewallet.repository.UserRepository;
import com.as.simplewallet.repository.WithdrawalRequestRepository;
import com.as.simplewallet.service.PinService;
import com.as.simplewallet.service.WithdrawalService;
import com.as.simplewallet.util.GenericExceptions;
import com.as.simplewallet.util.MaskUtil;
import com.as.simplewallet.util.MoneyUtil;
import com.as.simplewallet.util.PageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class WithdrawalServiceImpl implements WithdrawalService {

    private static final Map<String, String> SORTABLE_FIELDS = Map.of(
            "createdAt", "createdAt",
            "amount", "amount"
    );

    // digits only, 8 to 20 of them
    private static final String ACCOUNT_NUMBER_PATTERN = "\\d{8,20}";

    private final UserRepository userRepository;
    private final WithdrawalRequestRepository withdrawalRepository;
    private final WithdrawalProcessor withdrawalProcessor;
    private final WithdrawalMapper withdrawalMapper;
    private final PinService pinService;

    // Not @Transactional: the PIN check must be saved on its own, before the money
    // transaction (which lives in WithdrawalProcessor) starts.
    @Override
    public WithdrawalResponseDTO requestWithdrawal(String mobileNumber, WithdrawalRequestDTO requestDTO)
            throws WalletException {
        String bankName = requestDTO.getBankName().trim();
        String holderName = requestDTO.getAccountHolderName().trim();
        String accountNumber = requestDTO.getAccountNumber().trim();
        if (!accountNumber.matches(ACCOUNT_NUMBER_PATTERN)) {
            throw GenericExceptions.invalidBankAccount();
        }

        BigDecimal amount = MoneyUtil.normalize(requestDTO.getAmount());

        pinService.verifyPin(mobileNumber, requestDTO.getPin());

        return withdrawalProcessor.request(mobileNumber, bankName, holderName, accountNumber, amount);
    }

    @Override
    public WithdrawalPreviewResponseDTO previewWithdrawal(String mobileNumber,
                                                          WithdrawalPreviewRequestDTO requestDTO)
            throws WalletException {
        BigDecimal amount = MoneyUtil.normalize(requestDTO.getAmount());
        return withdrawalProcessor.preview(mobileNumber, amount);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<WithdrawalResponseDTO> getMyWithdrawals(
            String mobileNumber, int page, int size, String sortBy, String sortDir,
            WithdrawalStatusEnums status) throws WalletException {
        Pageable pageable = PageUtil.pageable(page, size, sortBy, sortDir, SORTABLE_FIELDS, "withdrawalId");

        UserEntity user = findUser(mobileNumber);

        Page<WithdrawalRequestEntity> result = status == null
                ? withdrawalRepository.findByUser(user, pageable)
                : withdrawalRepository.findByUserAndStatus(user, status, pageable);

        return PageUtil.toResponse(result, withdrawalMapper.toResponseList(result.getContent()), sortBy);
    }

    @Override
    @Transactional(readOnly = true)
    public WithdrawalResponseDTO getMyWithdrawal(String mobileNumber, Integer withdrawalId)
            throws WalletException {
        UserEntity user = findUser(mobileNumber);

        // a request of another user looks the same as one that does not exist
        WithdrawalRequestEntity withdrawal = withdrawalRepository
                .findByWithdrawalIdAndUser(withdrawalId, user)
                .orElseThrow(() -> GenericExceptions.withdrawalNotFound(withdrawalId));

        return withdrawalMapper.toResponse(withdrawal);
    }

    private UserEntity findUser(String mobileNumber) throws WalletException {
        return userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> GenericExceptions.userNotFound(MaskUtil.mobile(mobileNumber)));
    }
}