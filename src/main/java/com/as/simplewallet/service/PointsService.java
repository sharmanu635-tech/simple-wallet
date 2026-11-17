package com.as.simplewallet.service;

import com.as.simplewallet.entity.WalletEntity;
import com.as.simplewallet.entity.WalletTransactionEntity;

import java.math.BigDecimal;

// The reward point rules used inside money transactions. These methods must be called
// from a running database transaction, with the wallet already locked.
public interface PointsService {

    // gives the points of the amount range the payment falls in (nothing when no range fits)
    void earnForTransfer(WalletEntity wallet, WalletTransactionEntity transaction, BigDecimal amount);

    // the transaction can be empty, for points that come from a standalone coupon
    void addPoints(WalletEntity wallet, WalletTransactionEntity transaction, int points, String reason);
}