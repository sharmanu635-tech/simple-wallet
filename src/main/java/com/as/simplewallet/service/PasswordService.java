package com.as.simplewallet.service;

import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.request.*;
import com.as.simplewallet.payload.response.TokenResponseDTO;

public interface PasswordService {

    UserEntity issueTemporaryPassword(UserEntity user) throws WalletException;

    // first login: token + new password
    void firstLoginChangePassword(FirstLoginChangePasswordRequestDTO requestDTO) throws WalletException;

    // forgot password: email or mobile,OTP gives the token, token + new password
    void forgotPassword(ForgotPasswordRequestDTO requestDTO) throws WalletException;

    TokenResponseDTO verifyForgotPasswordOtp(VerifyOtpRequestDTO requestDTO) throws WalletException;

    void resetPassword(ResetPasswordRequestDTO requestDTO) throws WalletException;

    // change password (logged in):OTP is sent,OTP gives the token,
    // token + current password + new password
    void requestChangePasswordOtp(String mobileNumber) throws WalletException;

    TokenResponseDTO verifyChangePasswordOtp(String mobileNumber, ChangePasswordOtpRequestDTO requestDTO)
            throws WalletException;

    void changePassword(String mobileNumber, ChangePasswordRequestDTO requestDTO) throws WalletException;
}