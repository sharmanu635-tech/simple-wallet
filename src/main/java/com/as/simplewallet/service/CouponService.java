package com.as.simplewallet.service;

import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.entity.WalletTransactionEntity;
import com.as.simplewallet.enums.TransactionTypeEnums;
import com.as.simplewallet.exception.WalletException;

import java.math.BigDecimal;

// Must be called from a running database transaction, with the user's wallet already locked.
public interface CouponService {

    // Checks every rule of the coupon and works out what it gives. The type is the payment
    // type (LOAD), or empty when the coupon is claimed on its own.
    CouponGrant prepare(UserEntity user, String code, TransactionTypeEnums type, BigDecimal amount)
            throws WalletException;

    // counts the use and saves it, after the reward was paid
    void recordUsage(CouponGrant grant, UserEntity user, WalletTransactionEntity transaction);
}