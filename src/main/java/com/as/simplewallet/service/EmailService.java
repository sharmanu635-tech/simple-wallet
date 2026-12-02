package com.as.simplewallet.service;

import com.as.simplewallet.enums.OtpPurposeEnums;
import java.math.BigDecimal;

import java.time.LocalDateTime;

public interface EmailService {

    void sendOtpEmail(String toEmail, String recipientName, String otp,
                      OtpPurposeEnums purpose, int expiryMinutes);

    void sendTemporaryPasswordEmail(String toEmail, String recipientName, String temporaryPassword,
                                    String token, int expiryHours);

    // sent when someone logs in from a new device
    void sendNewLoginAlert(String toEmail, String recipientName, String deviceName, LocalDateTime loginTime);

    void sendPasswordChangedAlert(String toEmail, String recipientName);

    void sendPinChangedAlert(String toEmail, String recipientName);

    // sent once when the balance falls below the amount the user chose
    void sendLowBalanceAlert(String toEmail, String recipientName, BigDecimal balance, BigDecimal threshold);
}