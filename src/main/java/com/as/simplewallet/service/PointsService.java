package com.as.simplewallet.service;

import com.as.simplewallet.entity.WalletEntity;
import com.as.simplewallet.entity.WalletTransactionEntity;

import java.math.BigDecimal;

public interface PointsService {

    void earnForTransfer(WalletEntity wallet, WalletTransactionEntity transaction, BigDecimal amount);

    //for points that come from a standalone coupon
    void addPoints(WalletEntity wallet, WalletTransactionEntity transaction, int points, String reason);
}