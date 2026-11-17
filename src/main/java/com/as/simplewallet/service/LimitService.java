package com.as.simplewallet.service;

import com.as.simplewallet.entity.TransactionLimitEntity;
import com.as.simplewallet.entity.WalletEntity;
import com.as.simplewallet.enums.TransactionTypeEnums;
import com.as.simplewallet.exception.WalletException;

import java.math.BigDecimal;

public interface LimitService {

    TransactionLimitEntity getLimit(TransactionTypeEnums type) throws WalletException;

    // the minimum and the per-transaction maximum
    void checkAmountRange(TransactionLimitEntity limit, BigDecimal amount) throws WalletException;

    // the daily and the monthly limit for money going out (transfer and withdrawal together)
    void checkOutgoing(WalletEntity wallet, TransactionLimitEntity limit, BigDecimal amount)
            throws WalletException;

    // money that left the wallet today and this month (transfer plus withdrawal)
    BigDecimal sentToday(WalletEntity wallet);

    BigDecimal sentThisMonth(WalletEntity wallet);
}