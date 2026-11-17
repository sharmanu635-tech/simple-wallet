package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.CouponEntity;
import com.as.simplewallet.entity.CouponUsageEntity;
import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.entity.WalletTransactionEntity;
import com.as.simplewallet.enums.CouponRewardTypeEnums;
import com.as.simplewallet.enums.CouponValueTypeEnums;
import com.as.simplewallet.enums.TransactionTypeEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.repository.CouponRepository;
import com.as.simplewallet.repository.CouponUsageRepository;
import com.as.simplewallet.service.CouponGrant;
import com.as.simplewallet.service.CouponService;
import com.as.simplewallet.util.GenericExceptions;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final CouponRepository couponRepository;
    private final CouponUsageRepository usageRepository;

    @Override
    @Transactional(propagation = Propagation.MANDATORY, rollbackFor = Exception.class)
    public CouponGrant prepare(UserEntity user, String code, TransactionTypeEnums type, BigDecimal amount)
            throws WalletException {
        boolean claim = type == null;

        // locked until the transaction ends, so the usage counts below cannot change
        CouponEntity coupon = couponRepository.findWithLockByCode(code)
                .orElseThrow(() -> GenericExceptions.couponNotFound(code));

        if (!coupon.isActive()) {
            throw GenericExceptions.couponNotActive();
        }
        if (claim && !coupon.isStandalone()) {
            throw GenericExceptions.couponNeedsPayment();
        }

        LocalDate today = LocalDate.now();
        if (today.isBefore(coupon.getStartDate())) {
            throw GenericExceptions.couponNotStarted(coupon.getStartDate());
        }
        if (today.isAfter(coupon.getExpiryDate())) {
            throw GenericExceptions.couponExpired();
        }
        if (coupon.getUsedCount() >= coupon.getTotalUsageLimit()) {
            throw GenericExceptions.couponUsageLimitReached();
        }
        if (usageRepository.countByCouponAndUser(coupon, user) >= coupon.getPerUserLimit()) {
            throw GenericExceptions.couponUserLimitReached();
        }

        // the minimum amount and the payment type matter only when there is a payment
        if (!claim) {
            if (amount.compareTo(coupon.getMinAmount()) < 0) {
                throw GenericExceptions.couponMinimumAmount(coupon.getMinAmount());
            }
            if (coupon.getApplicableType() != type) {
                throw GenericExceptions.couponWrongType();
            }
        }

        // a percentage is taken from the payment, and a claim has no payment
        BigDecimal base = claim ? BigDecimal.ZERO : amount;

        if (coupon.getRewardType() == CouponRewardTypeEnums.CASHBACK) {
            return new CouponGrant(coupon, cashback(coupon, base), 0);
        }
        return new CouponGrant(coupon, BigDecimal.ZERO.setScale(2), points(coupon, base));
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void recordUsage(CouponGrant grant, UserEntity user, WalletTransactionEntity transaction) {
        CouponEntity coupon = grant.coupon();
        coupon.setUsedCount(coupon.getUsedCount() + 1);
        couponRepository.save(coupon);

        usageRepository.save(CouponUsageEntity.builder()
                .coupon(coupon)
                .user(user)
                .transaction(transaction)
                .cashbackAmount(grant.cashbackAmount())
                .points(grant.points())
                .build());
    }

    // ---------- helpers ----------

    // money, 2 decimals
    private BigDecimal cashback(CouponEntity coupon, BigDecimal base) {
        BigDecimal reward = coupon.getValueType() == CouponValueTypeEnums.PERCENTAGE
                ? base.multiply(coupon.getRewardValue()).divide(HUNDRED, 2, RoundingMode.HALF_UP)
                : coupon.getRewardValue();

        if (coupon.getCapAmount() != null && reward.compareTo(coupon.getCapAmount()) > 0) {
            reward = coupon.getCapAmount();
        }
        return reward.setScale(2, RoundingMode.HALF_UP);
    }

    // whole points, rounded down
    private int points(CouponEntity coupon, BigDecimal base) {
        BigDecimal reward = coupon.getValueType() == CouponValueTypeEnums.PERCENTAGE
                ? base.multiply(coupon.getRewardValue()).divide(HUNDRED, 0, RoundingMode.DOWN)
                : coupon.getRewardValue().setScale(0, RoundingMode.DOWN);

        if (coupon.getCapAmount() != null && reward.compareTo(coupon.getCapAmount()) > 0) {
            reward = coupon.getCapAmount().setScale(0, RoundingMode.DOWN);
        }
        return reward.intValue();
    }
}