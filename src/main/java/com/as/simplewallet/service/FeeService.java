package com.as.simplewallet.service;

import com.as.simplewallet.enums.TransactionTypeEnums;
import com.as.simplewallet.exception.WalletException;

import java.math.BigDecimal;

public interface FeeService {

    // the fee for this amount, read from the fee_settings table (2 decimals).
    // It is only for types that have a fee setting: TRANSFER and WITHDRAWAL.
    BigDecimal calculate(TransactionTypeEnums type, BigDecimal amount) throws WalletException;
}