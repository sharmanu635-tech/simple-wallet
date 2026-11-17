package com.as.simplewallet.service;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.request.LoadMoneyRequestDTO;
import com.as.simplewallet.payload.request.LowBalanceAlertRequestDTO;
import com.as.simplewallet.payload.response.TransactionResponseDTO;
import com.as.simplewallet.payload.response.WalletResponseDTO;

public interface WalletService {

    WalletResponseDTO getMyWallet(String mobileNumber) throws WalletException;

    // adds money to the wallet (there is no payment gateway, no fee and no PIN for a load)
    TransactionResponseDTO loadMoney(String mobileNumber, LoadMoneyRequestDTO requestDTO)
            throws WalletException;

    WalletResponseDTO setLowBalanceAlert(String mobileNumber, LowBalanceAlertRequestDTO requestDTO)
            throws WalletException;

    WalletResponseDTO clearLowBalanceAlert(String mobileNumber) throws WalletException;
}