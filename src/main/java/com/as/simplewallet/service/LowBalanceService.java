package com.as.simplewallet.service;

import com.as.simplewallet.entity.WalletEntity;

public interface LowBalanceService {

    void check(WalletEntity wallet);
}