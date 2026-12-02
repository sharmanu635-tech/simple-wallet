package com.as.simplewallet.service;

import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.entity.WalletTransactionEntity;
import com.as.simplewallet.enums.TransactionTypeEnums;
import com.as.simplewallet.exception.WalletException;

import java.math.BigDecimal;

// Must be called with the user's wallet already locked.
public interface CouponService {

    CouponGrant prepare(UserEntity user, String code, TransactionTypeEnums type, BigDecimal amount)
            throws WalletException;

    // counts the use and saves it, after the reward was paid
    void recordUsage(CouponGrant grant, UserEntity user, WalletTransactionEntity transaction);
}