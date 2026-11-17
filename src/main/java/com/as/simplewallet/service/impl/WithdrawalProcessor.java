package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.TransactionLimitEntity;
import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.entity.WalletEntity;
import com.as.simplewallet.entity.WalletTransactionEntity;
import com.as.simplewallet.entity.WithdrawalRequestEntity;
import com.as.simplewallet.enums.EntryPurposeEnums;
import com.as.simplewallet.enums.TransactionStatusEnums;
import com.as.simplewallet.enums.TransactionTypeEnums;
import com.as.simplewallet.enums.WithdrawalStatusEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.mapper.WithdrawalMapper;
import com.as.simplewallet.payload.response.AdminWithdrawalResponseDTO;
import com.as.simplewallet.payload.response.WithdrawalPreviewResponseDTO;
import com.as.simplewallet.payload.response.WithdrawalResponseDTO;
import com.as.simplewallet.repository.UserRepository;
import com.as.simplewallet.repository.WalletRepository;
import com.as.simplewallet.repository.WalletTransactionRepository;
import com.as.simplewallet.repository.WithdrawalRequestRepository;
import com.as.simplewallet.service.FeeService;
import com.as.simplewallet.service.LimitService;
import com.as.simplewallet.util.GenericExceptions;
import com.as.simplewallet.util.MaskUtil;
import com.as.simplewallet.util.ReferenceUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.as.simplewallet.service.LowBalanceService;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Every method here runs in one database transaction: when anything fails, nothing is saved.
@Component
@RequiredArgsConstructor
public class WithdrawalProcessor {

    private static final String REMARK_PREFIX = "Bank transfer to ";

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;
    private final WithdrawalRequestRepository withdrawalRepository;
    private final LimitService limitService;
    private final FeeService feeService;
    private final LedgerPoster ledgerPoster;
    private final WithdrawalMapper withdrawalMapper;
    private final LowBalanceService lowBalanceService;

    // ---------- user: request ----------

    // The amount and the fee leave the wallet now. The transaction stays PENDING until
    // an admin decides.
    @Transactional(rollbackFor = Exception.class)
    public WithdrawalResponseDTO request(String mobileNumber, String bankName, String accountHolderName,
                                         String accountNumber, BigDecimal amount) throws WalletException {
        UserEntity user = findUser(mobileNumber);
        WalletEntity wallet = lockWallet(getOrCreateWalletId(user), MaskUtil.mobile(mobileNumber));

        BigDecimal fee = checkWithdraw(wallet, amount);

        WalletTransactionEntity transaction = transactionRepository.save(
                WalletTransactionEntity.builder()
                        .referenceNo(ReferenceUtil.generate())
                        .type(TransactionTypeEnums.WITHDRAWAL)
                        .status(TransactionStatusEnums.PENDING)
                        .amount(amount)
                        .feeAmount(fee)
                        .senderWallet(wallet)
                        .remarks(REMARK_PREFIX + bankName)
                        .build());

        ledgerPoster.debit(wallet, transaction, amount, EntryPurposeEnums.PRINCIPAL);
        if (fee.signum() > 0) {
            // the fee has its own ledger entry
            ledgerPoster.debit(wallet, transaction, fee, EntryPurposeEnums.FEE);
        }
        // checked once, after the fee too, so the alert shows the final balance
        lowBalanceService.check(wallet);

        WithdrawalRequestEntity withdrawal = withdrawalRepository.save(
                WithdrawalRequestEntity.builder()
                        .user(user)
                        .transaction(transaction)
                        .bankName(bankName)
                        .accountHolderName(accountHolderName)
                        .accountNumber(accountNumber)
                        .amount(amount)
                        .feeAmount(fee)
                        .status(WithdrawalStatusEnums.PENDING)
                        .build());

        return withdrawalMapper.toResponse(withdrawal);
    }

    // nothing is changed here, except that a user without a wallet gets one
    @Transactional(rollbackFor = Exception.class)
    public WithdrawalPreviewResponseDTO preview(String mobileNumber, BigDecimal amount)
            throws WalletException {
        UserEntity user = findUser(mobileNumber);
        WalletEntity wallet = getOrCreateWallet(user);

        BigDecimal fee = checkWithdraw(wallet, amount);
        BigDecimal total = amount.add(fee);

        return WithdrawalPreviewResponseDTO.builder()
                .amount(amount)
                .feeAmount(fee)
                .totalAmount(total)
                .balanceAfter(wallet.getBalance().subtract(total))
                .build();
    }

    // ---------- admin: approve ----------

    // The money already left the wallet when the request was made, so approving only changes
    // the status.
    @Transactional(rollbackFor = Exception.class)
    public AdminWithdrawalResponseDTO approve(String adminMobileNumber, Integer withdrawalId)
            throws WalletException {
        UserEntity admin = findUser(adminMobileNumber);
        WithdrawalRequestEntity withdrawal = lockRequest(withdrawalId);
        ensurePending(withdrawal);

        WalletTransactionEntity transaction = withdrawal.getTransaction();
        transaction.setStatus(TransactionStatusEnums.SUCCESS);
        transactionRepository.save(transaction);

        withdrawal.setStatus(WithdrawalStatusEnums.APPROVED);
        withdrawal.setReviewedBy(admin);
        withdrawal.setReviewedAt(LocalDateTime.now());
        withdrawalRepository.save(withdrawal);

        return withdrawalMapper.toAdminResponse(withdrawal);
    }

    // ---------- admin: reject ----------

    // The amount and the fee go back to the wallet, each with its own ledger entry.
    @Transactional(rollbackFor = Exception.class)
    public AdminWithdrawalResponseDTO reject(String adminMobileNumber, Integer withdrawalId, String reason)
            throws WalletException {
        UserEntity admin = findUser(adminMobileNumber);
        WithdrawalRequestEntity withdrawal = lockRequest(withdrawalId);
        ensurePending(withdrawal);

        if (reason == null || reason.isBlank()) {
            throw GenericExceptions.withdrawalRejectReasonRequired();
        }
        String cleanReason = reason.trim();

        WalletTransactionEntity transaction = withdrawal.getTransaction();
        WalletEntity wallet = lockWallet(transaction.getSenderWallet().getWalletId(),
                MaskUtil.mobile(withdrawal.getUser().getMobileNumber()));

        ledgerPoster.credit(wallet, transaction, withdrawal.getAmount(), EntryPurposeEnums.REFUND);
        if (withdrawal.getFeeAmount().signum() > 0) {
            ledgerPoster.credit(wallet, transaction, withdrawal.getFeeAmount(), EntryPurposeEnums.REFUND);
        }

        // the balance went up, so a low-balance alert can be armed again
        lowBalanceService.check(wallet);

        // FAILED also stops this payment from counting in the daily and monthly limits
        transaction.setStatus(TransactionStatusEnums.FAILED);
        transactionRepository.save(transaction);

        withdrawal.setStatus(WithdrawalStatusEnums.REJECTED);
        withdrawal.setRejectionReason(cleanReason);
        withdrawal.setReviewedBy(admin);
        withdrawal.setReviewedAt(LocalDateTime.now());
        withdrawalRepository.save(withdrawal);

        return withdrawalMapper.toAdminResponse(withdrawal);
    }

    // ---------- helpers ----------

    // The rules of a withdrawal. The preview and the real request both use it, so they always
    // give the same answer. Returns the fee.
    private BigDecimal checkWithdraw(WalletEntity wallet, BigDecimal amount) throws WalletException {
        if (!wallet.isActive()) {
            throw GenericExceptions.walletNotActive();
        }

        TransactionLimitEntity limit = limitService.getLimit(TransactionTypeEnums.WITHDRAWAL);
        limitService.checkAmountRange(limit, amount);
        limitService.checkOutgoing(wallet, limit, amount);

        BigDecimal fee = feeService.calculate(TransactionTypeEnums.WITHDRAWAL, amount);
        if (wallet.getBalance().compareTo(amount.add(fee)) < 0) {
            throw GenericExceptions.insufficientBalance();
        }
        return fee;
    }

    private void ensurePending(WithdrawalRequestEntity withdrawal) throws WalletException {
        if (withdrawal.getStatus() != WithdrawalStatusEnums.PENDING) {
            throw GenericExceptions.withdrawalAlreadyDecided(
                    withdrawal.getStatus().name().toLowerCase());
        }
    }

    // locks the request row, so two admins cannot approve or reject the same request
    private WithdrawalRequestEntity lockRequest(Integer withdrawalId) throws WalletException {
        return withdrawalRepository.findWithLockByWithdrawalId(withdrawalId)
                .orElseThrow(() -> GenericExceptions.withdrawalNotFound(withdrawalId));
    }

    private UserEntity findUser(String mobileNumber) throws WalletException {
        return userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> GenericExceptions.userNotFound(MaskUtil.mobile(mobileNumber)));
    }

    private Integer getOrCreateWalletId(UserEntity user) {
        return walletRepository.findWalletIdByUser(user)
                .orElseGet(() -> walletRepository.save(WalletEntity.builder().user(user).build())
                        .getWalletId());
    }

    private WalletEntity getOrCreateWallet(UserEntity user) {
        return walletRepository.findByUser(user)
                .orElseGet(() -> walletRepository.save(WalletEntity.builder().user(user).build()));
    }

    // locks the wallet row until the transaction ends
    private WalletEntity lockWallet(Integer walletId, String mobileForError) throws WalletException {
        return walletRepository.findWithLockByWalletId(walletId)
                .orElseThrow(() -> GenericExceptions.walletNotFound(mobileForError));
    }
}