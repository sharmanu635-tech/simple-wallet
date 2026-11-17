package com.as.simplewallet.service.impl;

import com.as.simplewallet.enums.OtpPurposeEnums;
import com.as.simplewallet.service.EmailService;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import java.math.BigDecimal;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private static final String OTP_TEMPLATE = "email/otp";
    private static final String ALERT_TEMPLATE = "email/alert";
    private static final String TEMPORARY_PASSWORD_TEMPLATE = "email/temporary-password";
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${app.mail.from}")
    private String fromAddress;

    @Value("${app.mail.from-name}")
    private String fromName;

    @Async
    @Override
    public void sendOtpEmail(String toEmail, String recipientName, String otp,
                             OtpPurposeEnums purpose, int expiryMinutes) {
        String subject;
        String intro;

        if (purpose == OtpPurposeEnums.FORGOT_PASSWORD) {
            subject = "Reset your password";
            intro = "Use the code below to reset your password.";
        } else {
            subject = "Change your password";
            intro = "Use the code below to change your password.";
        }

        try {
            Context context = new Context();
            context.setVariable("name", recipientName != null ? recipientName : "there");
            context.setVariable("heading", subject);
            context.setVariable("intro", intro);
            context.setVariable("otp", otp);
            context.setVariable("expiryMinutes", expiryMinutes);

            send(toEmail, subject, templateEngine.process(OTP_TEMPLATE, context));
            log.info("Email '{}' sent to {}", subject, toEmail);
        } catch (Exception e) {
            log.error("Failed to send email '{}' to {}", subject, toEmail, e);
        }
    }

    @Async
    @Override
    public void sendTemporaryPasswordEmail(String toEmail, String recipientName, String temporaryPassword,
                                           String token, int expiryHours) {
        String subject = "Your Simple Wallet account";

        try {
            Context context = new Context();
            context.setVariable("name", recipientName != null ? recipientName : "there");
            context.setVariable("temporaryPassword", temporaryPassword);
            context.setVariable("token", token);
            context.setVariable("expiryHours", expiryHours);

            send(toEmail, subject, templateEngine.process(TEMPORARY_PASSWORD_TEMPLATE, context));
            log.info("Email '{}' sent to {}", subject, toEmail);
        } catch (Exception e) {
            log.error("Failed to send email '{}' to {}", subject, toEmail, e);
        }
    }

    @Async
    @Override
    public void sendNewLoginAlert(String toEmail, String recipientName, String deviceName,
                                  LocalDateTime loginTime) {
        String message = "We noticed a new login to your Simple Wallet account from " + deviceName
                + " on " + loginTime.format(TIME_FORMAT) + ".";
        sendAlert(toEmail, recipientName, "New login to your account", message);
    }

    @Async
    @Override
    public void sendPasswordChangedAlert(String toEmail, String recipientName) {
        sendAlert(toEmail, recipientName, "Your password was changed",
                "The password of your Simple Wallet account was just changed.");
    }

    @Async
    @Override
    public void sendPinChangedAlert(String toEmail, String recipientName) {
        sendAlert(toEmail, recipientName, "Your transaction PIN was changed",
                "The transaction PIN of your Simple Wallet account was just changed.");
    }

    @Async
    @Override
    public void sendLowBalanceAlert(String toEmail, String recipientName, BigDecimal balance,
                                    BigDecimal threshold) {
        String message = "Your Simple Wallet balance is Rs. " + balance.toPlainString()
                + ", which is below your alert amount of Rs. " + threshold.toPlainString() + ".";
        sendAlert(toEmail, recipientName, "Low wallet balance", message);
    }

    // ---------- helpers ----------

    private void sendAlert(String toEmail, String recipientName, String subject, String message) {
        try {
            Context context = new Context();
            context.setVariable("name", recipientName != null ? recipientName : "there");
            context.setVariable("heading", subject);
            context.setVariable("message", message);

            send(toEmail, subject, templateEngine.process(ALERT_TEMPLATE, context));
            log.info("Email '{}' sent to {}", subject, toEmail);
        } catch (Exception e) {
            log.error("Failed to send email '{}' to {}", subject, toEmail, e);
        }
    }

    private void send(String toEmail, String subject, String htmlBody) throws Exception {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, StandardCharsets.UTF_8.name());
        helper.setFrom(fromAddress, fromName);
        helper.setTo(toEmail);
        helper.setSubject(subject);
        helper.setText(htmlBody, true);
        mailSender.send(mimeMessage);
    }
}