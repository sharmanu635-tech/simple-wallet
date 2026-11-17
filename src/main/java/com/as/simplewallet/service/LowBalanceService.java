package com.as.simplewallet.service;

import com.as.simplewallet.entity.WalletEntity;

public interface LowBalanceService {

    // Call this after the balance of a wallet changed, inside the money transaction.
    // It sends the alert once when the balance is below the user's amount, and arms the
    // alert again when the balance is back at or above it.
    void check(WalletEntity wallet);
}