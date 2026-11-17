package com.as.simplewallet.service;

import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.request.*;
import com.as.simplewallet.payload.response.TokenResponseDTO;

public interface PasswordService {

    // Gives the user a new random temporary password (it follows the password policy), marks
    // the password as "must change", makes the first login token, and emails both.
    // Used by register now, and by the admin reset in Part 2. Returns the saved user.
    UserEntity issueTemporaryPassword(UserEntity user) throws WalletException;

    // first login: token + new password
    void firstLoginChangePassword(FirstLoginChangePasswordRequestDTO requestDTO) throws WalletException;

    // forgot password: 1) email or mobile, 2) OTP gives the token, 3) token + new password
    void forgotPassword(ForgotPasswordRequestDTO requestDTO) throws WalletException;

    TokenResponseDTO verifyForgotPasswordOtp(VerifyOtpRequestDTO requestDTO) throws WalletException;

    void resetPassword(ResetPasswordRequestDTO requestDTO) throws WalletException;

    // change password (logged in): 1) OTP is sent, 2) OTP gives the token,
    // 3) token + current password + new password
    void requestChangePasswordOtp(String mobileNumber) throws WalletException;

    TokenResponseDTO verifyChangePasswordOtp(String mobileNumber, ChangePasswordOtpRequestDTO requestDTO)
            throws WalletException;

    void changePassword(String mobileNumber, ChangePasswordRequestDTO requestDTO) throws WalletException;
}