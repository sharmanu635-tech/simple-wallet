package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.TransactionLimitEntity;
import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.entity.WalletEntity;
import com.as.simplewallet.entity.WalletTransactionEntity;
import com.as.simplewallet.enums.EntryPurposeEnums;
import com.as.simplewallet.enums.TransactionStatusEnums;
import com.as.simplewallet.enums.TransactionTypeEnums;
import com.as.simplewallet.enums.UserRoleEnums;
import com.as.simplewallet.enums.UserStatusEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.mapper.WalletMapper;
import com.as.simplewallet.payload.response.CouponClaimResponseDTO;
import com.as.simplewallet.payload.response.ReceiverLookupResponseDTO;
import com.as.simplewallet.payload.response.SendPreviewResponseDTO;
import com.as.simplewallet.payload.response.TransactionResponseDTO;
import com.as.simplewallet.repository.UserRepository;
import com.as.simplewallet.repository.WalletRepository;
import com.as.simplewallet.repository.WalletTransactionRepository;
import com.as.simplewallet.service.CouponGrant;
import com.as.simplewallet.service.CouponService;
import com.as.simplewallet.service.FeeService;
import com.as.simplewallet.service.LimitService;
import com.as.simplewallet.service.LowBalanceService;
import com.as.simplewallet.service.PointsService;
import com.as.simplewallet.util.GenericExceptions;
import com.as.simplewallet.util.MaskUtil;
import com.as.simplewallet.util.ReferenceUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

// Every method here runs in one database transaction: when anything fails, nothing is saved.
// The wallet is always locked first, and the coupon second, in every method.
@Component
@RequiredArgsConstructor
public class MoneyProcessor {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;
    private final LimitService limitService;
    private final FeeService feeService;
    private final LedgerPoster ledgerPoster;
    private final LowBalanceService lowBalanceService;
    private final PointsService pointsService;
    private final CouponService couponService;
    private final WalletMapper walletMapper;

    // ---------- load money (no fee) ----------

    // The coupon is optional. When it fails any coupon rule, the whole load is refused and
    // nothing is credited. Its cashback is a separate CASHBACK transaction.
    @Transactional(rollbackFor = Exception.class)
    public TransactionResponseDTO load(String mobileNumber, BigDecimal amount, String remarks,
                                       String couponCode) throws WalletException {
        UserEntity user = findUser(mobileNumber);
        WalletEntity wallet = lockWallet(getOrCreateWalletId(user), mobileNumber);

        if (!wallet.isActive()) {
            throw GenericExceptions.walletNotActive();
        }

        TransactionLimitEntity limit = limitService.getLimit(TransactionTypeEnums.LOAD);
        limitService.checkAmountRange(limit, amount);

        CouponGrant grant = null;
        if (couponCode != null) {
            grant = couponService.prepare(user, couponCode, TransactionTypeEnums.LOAD, amount);
        }

        WalletTransactionEntity transaction = transactionRepository.save(
                WalletTransactionEntity.builder()
                        .referenceNo(ReferenceUtil.generate())
                        .type(TransactionTypeEnums.LOAD)
                        .status(TransactionStatusEnums.SUCCESS)
                        .amount(amount)
                        .feeAmount(BigDecimal.ZERO.setScale(2))
                        .receiverWallet(wallet)
                        .remarks(remarks)
                        .build());

        // the money comes from outside the wallet system, so there is only a credit
        ledgerPoster.credit(wallet, transaction, amount, EntryPurposeEnums.PRINCIPAL);

        WalletTransactionEntity cashbackTransaction = null;
        if (grant != null) {
            cashbackTransaction = applyCouponReward(grant, user, wallet, transaction);
        }

        // the balance changed, so the low-balance alert is checked
        lowBalanceService.check(wallet);

        TransactionResponseDTO response = walletMapper.toTransaction(transaction);
        if (grant != null) {
            response.setCouponCode(grant.coupon().getCode());
            response.setCashbackAmount(grant.cashbackAmount());
            response.setCashbackReferenceNo(
                    cashbackTransaction == null ? null : cashbackTransaction.getReferenceNo());
            response.setBonusPoints(grant.points());
        }
        return response;
    }

    // ---------- send money ----------

    @Transactional(rollbackFor = Exception.class)
    public TransactionResponseDTO send(String senderMobile, String receiverMobile, BigDecimal amount,
                                       String remarks) throws WalletException {
        if (senderMobile.equals(receiverMobile)) {
            throw GenericExceptions.cannotSendToSelf();
        }

        UserEntity sender = findUser(senderMobile);
        UserEntity receiver = findReceiver(receiverMobile);

        Integer senderWalletId = getOrCreateWalletId(sender);
        Integer receiverWalletId = getOrCreateWalletId(receiver);

        // Both wallets are locked, always the lower id first, so two payments in opposite
        // directions cannot block each other forever.
        WalletEntity senderWallet;
        WalletEntity receiverWallet;
        if (senderWalletId < receiverWalletId) {
            senderWallet = lockWallet(senderWalletId, MaskUtil.mobile(senderMobile));
            receiverWallet = lockWallet(receiverWalletId, receiverMobile);
        } else {
            receiverWallet = lockWallet(receiverWalletId, receiverMobile);
            senderWallet = lockWallet(senderWalletId, MaskUtil.mobile(senderMobile));
        }

        BigDecimal fee = checkSend(senderWallet, receiverWallet, receiver, amount);

        WalletTransactionEntity transaction = transactionRepository.save(
                WalletTransactionEntity.builder()
                        .referenceNo(ReferenceUtil.generate())
                        .type(TransactionTypeEnums.TRANSFER)
                        .status(TransactionStatusEnums.SUCCESS)
                        .amount(amount)
                        .feeAmount(fee)
                        .senderWallet(senderWallet)
                        .receiverWallet(receiverWallet)
                        .remarks(remarks)
                        .build());

        ledgerPoster.debit(senderWallet, transaction, amount, EntryPurposeEnums.PRINCIPAL);
        if (fee.signum() > 0) {
            // the fee has its own ledger entry
            ledgerPoster.debit(senderWallet, transaction, fee, EntryPurposeEnums.FEE);
        }
        ledgerPoster.credit(receiverWallet, transaction, amount, EntryPurposeEnums.PRINCIPAL);

        // points are earned only by the sender, from the amount range of the payment
        pointsService.earnForTransfer(senderWallet, transaction, amount);

        // checked once, after the fee too, so the alert shows the final balance
        lowBalanceService.check(senderWallet);
        lowBalanceService.check(receiverWallet);

        return walletMapper.toTransaction(transaction);
    }

    // ---------- claim a standalone coupon (no payment) ----------

    @Transactional(rollbackFor = Exception.class)
    public CouponClaimResponseDTO claimCoupon(String mobileNumber, String code) throws WalletException {
        UserEntity user = findUser(mobileNumber);
        WalletEntity wallet = lockWallet(getOrCreateWalletId(user), mobileNumber);

        if (!wallet.isActive()) {
            throw GenericExceptions.walletNotActive();
        }

        // no payment type means a claim
        CouponGrant grant = couponService.prepare(user, code, null, BigDecimal.ZERO);

        WalletTransactionEntity cashbackTransaction = applyCouponReward(grant, user, wallet, null);

        // the balance may have gone up, so a low-balance alert can be armed again
        lowBalanceService.check(wallet);

        return CouponClaimResponseDTO.builder()
                .couponCode(grant.coupon().getCode())
                .rewardType(grant.coupon().getRewardType())
                .cashbackAmount(grant.cashbackAmount())
                .points(grant.points())
                .referenceNo(cashbackTransaction == null ? null : cashbackTransaction.getReferenceNo())
                .build();
    }

    // ---------- preview and lookup (no money moves) ----------

    @Transactional(rollbackFor = Exception.class)
    public SendPreviewResponseDTO preview(String senderMobile, String receiverMobile, BigDecimal amount)
            throws WalletException {
        if (senderMobile.equals(receiverMobile)) {
            throw GenericExceptions.cannotSendToSelf();
        }

        UserEntity sender = findUser(senderMobile);
        UserEntity receiver = findReceiver(receiverMobile);

        WalletEntity senderWallet = getOrCreateWallet(sender);
        WalletEntity receiverWallet = getOrCreateWallet(receiver);

        BigDecimal fee = checkSend(senderWallet, receiverWallet, receiver, amount);
        BigDecimal total = amount.add(fee);

        return SendPreviewResponseDTO.builder()
                .receiverName(fullName(receiver))
                .receiverMobileNumber(MaskUtil.mobile(receiverMobile))
                .amount(amount)
                .feeAmount(fee)
                .totalAmount(total)
                .balanceAfter(senderWallet.getBalance().subtract(total))
                .build();
    }

    @Transactional(rollbackFor = Exception.class)
    public ReceiverLookupResponseDTO lookupReceiver(String senderMobile, String receiverMobile)
            throws WalletException {
        if (senderMobile.equals(receiverMobile)) {
            throw GenericExceptions.cannotSendToSelf();
        }

        UserEntity receiver = findReceiver(receiverMobile);
        WalletEntity receiverWallet = getOrCreateWallet(receiver);

        if (!receiverWallet.isActive() || receiver.getStatus() != UserStatusEnums.ACTIVE) {
            throw GenericExceptions.walletNotActive();
        }

        return ReceiverLookupResponseDTO.builder()
                .receiverName(fullName(receiver))
                .receiverMobileNumber(MaskUtil.mobile(receiverMobile))
                .build();
    }

    // ---------- helpers ----------

    // The rules of a payment. The preview and the real payment both use it, so they always
    // give the same answer. Returns the fee.
    private BigDecimal checkSend(WalletEntity senderWallet, WalletEntity receiverWallet,
                                 UserEntity receiver, BigDecimal amount) throws WalletException {
        if (!senderWallet.isActive()) {
            throw GenericExceptions.walletNotActive();
        }
        if (!receiverWallet.isActive() || receiver.getStatus() != UserStatusEnums.ACTIVE) {
            throw GenericExceptions.walletNotActive();
        }

        TransactionLimitEntity limit = limitService.getLimit(TransactionTypeEnums.TRANSFER);
        limitService.checkAmountRange(limit, amount);
        limitService.checkOutgoing(senderWallet, limit, amount);

        BigDecimal fee = feeService.calculate(TransactionTypeEnums.TRANSFER, amount);
        if (senderWallet.getBalance().compareTo(amount.add(fee)) < 0) {
            throw GenericExceptions.insufficientBalance();
        }
        return fee;
    }

    // Pays what the coupon gives and counts the use. Cashback is its own CASHBACK
    // transaction with its own ledger entry, and the points go to the reward history.
    // Returns the cashback transaction (empty when the coupon gave no cashback).
    private WalletTransactionEntity applyCouponReward(CouponGrant grant, UserEntity user, WalletEntity wallet,
                                                      WalletTransactionEntity relatedTransaction) {
        String code = grant.coupon().getCode();

        WalletTransactionEntity cashbackTransaction = null;
        if (grant.cashbackAmount().signum() > 0) {
            cashbackTransaction = transactionRepository.save(
                    WalletTransactionEntity.builder()
                            .referenceNo(ReferenceUtil.generate())
                            .type(TransactionTypeEnums.CASHBACK)
                            .status(TransactionStatusEnums.SUCCESS)
                            .amount(grant.cashbackAmount())
                            .feeAmount(BigDecimal.ZERO.setScale(2))
                            .receiverWallet(wallet)
                            .remarks("Cashback for coupon " + code)
                            .build());
            ledgerPoster.credit(wallet, cashbackTransaction, grant.cashbackAmount(),
                    EntryPurposeEnums.PRINCIPAL);
        }

        if (grant.points() > 0) {
            pointsService.addPoints(wallet, relatedTransaction, grant.points(),
                    "Bonus points for coupon " + code);
        }

        couponService.recordUsage(grant, user,
                cashbackTransaction != null ? cashbackTransaction : relatedTransaction);
        return cashbackTransaction;
    }

    private UserEntity findUser(String mobileNumber) throws WalletException {
        return userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> GenericExceptions.userNotFound(MaskUtil.mobile(mobileNumber)));
    }

    // only normal users have wallets, an admin looks the same as a missing user
    private UserEntity findReceiver(String receiverMobile) throws WalletException {
        return userRepository.findByMobileNumber(receiverMobile)
                .filter(user -> user.getRole() == UserRoleEnums.USER)
                .orElseThrow(() -> GenericExceptions.walletNotFound(receiverMobile));
    }

    // Only the id is read here, so the wallet itself is loaded just once, after it is
    // locked, and its balance is always fresh. A user who has no wallet yet gets one.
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

    private String fullName(UserEntity user) {
        return user.getFirstName() + " " + user.getLastName();
    }
}