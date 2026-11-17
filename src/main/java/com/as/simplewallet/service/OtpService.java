package com.as.simplewallet.service;

import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.enums.OtpPurposeEnums;
import com.as.simplewallet.exception.WalletException;

public interface OtpService {

    // makes a new OTP, saves its hash and emails it. Wrong timing is refused: the user must
    // wait between two requests, and only a few OTPs are allowed in one hour.
    void issue(UserEntity user, OtpPurposeEnums purpose) throws WalletException;

    // checks the OTP, counts a wrong attempt, and marks a correct OTP as used
    void verify(UserEntity user, OtpPurposeEnums purpose, String otp) throws WalletException;
}