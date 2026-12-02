package com.as.simplewallet.service;

import com.as.simplewallet.enums.TransactionTypeEnums;
import com.as.simplewallet.exception.WalletException;

import java.math.BigDecimal;

public interface FeeService {

    // TRANSFER and WITHDRAWAL.
    BigDecimal calculate(TransactionTypeEnums type, BigDecimal amount) throws WalletException;
}