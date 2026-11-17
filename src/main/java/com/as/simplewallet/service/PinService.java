package com.as.simplewallet.service;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.request.ChangePinRequestDTO;
import com.as.simplewallet.payload.request.ResetPinRequestDTO;
import com.as.simplewallet.payload.request.SetPinRequestDTO;

public interface PinService {

    void setPin(String mobileNumber, SetPinRequestDTO requestDTO) throws WalletException;

    void changePin(String mobileNumber, ChangePinRequestDTO requestDTO) throws WalletException;

    // for a user who forgot the PIN: the account password is needed
    void resetPin(String mobileNumber, ResetPinRequestDTO requestDTO) throws WalletException;

    // used by transfer and withdraw before money leaves the wallet
    void verifyPin(String mobileNumber, String pin) throws WalletException;
}