package com.as.simplewallet.service.impl;

import com.as.simplewallet.config.OtpProperties;
import com.as.simplewallet.entity.OtpTokenEntity;
import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.enums.OtpPurposeEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.repository.OtpTokenRepository;
import com.as.simplewallet.service.EmailService;
import com.as.simplewallet.service.OtpService;
import com.as.simplewallet.util.GenericExceptions;
import com.as.simplewallet.util.MaskUtil;
import com.as.simplewallet.util.OtpUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OtpServiceImpl implements OtpService {

    private final OtpTokenRepository otpTokenRepository;
    private final OtpProperties otpProperties;
    private final OtpUtil otpUtil;
    private final EmailService emailService;

    @Override
    @Transactional
    public void issue(UserEntity user, OtpPurposeEnums purpose) throws WalletException {
        LocalDateTime now = LocalDateTime.now();

        // 1. the user must wait a little between two requests
        Optional<OtpTokenEntity> latest =
                otpTokenRepository.findFirstByUserAndPurposeOrderByCreatedAtDesc(user, purpose);
        if (latest.isPresent()) {
            LocalDateTime nextAllowed = latest.get().getCreatedAt()
                    .plusSeconds(otpProperties.getResendCooldownSeconds());
            if (now.isBefore(nextAllowed)) {
                long seconds = Math.max(1, Duration.between(now, nextAllowed).getSeconds());
                throw GenericExceptions.otpResendTooSoon(seconds);
            }
        }

        // 2. only a few OTPs are allowed in one hour (the first one plus the resends)
        LocalDateTime hourAgo = now.minusHours(1);
        long sentInLastHour = otpTokenRepository
                .countByUserAndPurposeAndCreatedAtAfter(user, purpose, hourAgo);
        if (sentInLastHour > otpProperties.getMaxResendsPerHour()) {
            // the user can ask again when the oldest OTP of the last hour is one hour old
            long minutes = otpTokenRepository
                    .findFirstByUserAndPurposeAndCreatedAtAfterOrderByCreatedAtAsc(user, purpose, hourAgo)
                    .map(oldest -> minutesUntil(now, oldest.getCreatedAt().plusHours(1)))
                    .orElse(60L);
            throw GenericExceptions.tooManyOtpRequests(minutes);
        }

        // 3. make, save and send the OTP
        String otp = otpUtil.generate();

        otpTokenRepository.save(OtpTokenEntity.builder()
                .user(user)
                .purpose(purpose)
                .otpHash(otpUtil.hash(otp))
                .expiresAt(now.plusMinutes(otpProperties.getExpiryMinutes()))
                .createdAt(now)
                .build());

        // for local development only: keep log-in-console false everywhere else
        if (otpProperties.isLogInConsole()) {
            log.info("[DEV ONLY] {} OTP for {}: {}", purpose, MaskUtil.mobile(user.getMobileNumber()), otp);
        }

        // the email is the last thing we do
        emailService.sendOtpEmail(user.getEmail(), user.getFirstName(), otp, purpose,
                otpProperties.getExpiryMinutes());
    }

    // Runs in its own transaction, so a wrong attempt stays saved even when the method that
    // called it is rolled back.
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void verify(UserEntity user, OtpPurposeEnums purpose, String otp) throws WalletException {
        OtpTokenEntity token = otpTokenRepository
                .findFirstByUserAndPurposeOrderByCreatedAtDesc(user, purpose)
                .orElseThrow(GenericExceptions::otpRequestNotFound);

        if (token.isUsed()) {
            throw GenericExceptions.otpAlreadyUsed();
        }

        if (token.getAttempts() >= otpProperties.getMaxAttempts()) {
            throw GenericExceptions.tooManyOtpAttempts();
        }

        if (LocalDateTime.now().isAfter(token.getExpiresAt())) {
            throw GenericExceptions.otpExpired();
        }

        if (!otpUtil.matches(otp, token.getOtpHash())) {
            token.setAttempts(token.getAttempts() + 1);
            otpTokenRepository.save(token);

            if (token.getAttempts() >= otpProperties.getMaxAttempts()) {
                throw GenericExceptions.tooManyOtpAttempts();
            }
            throw GenericExceptions.invalidOtp();
        }

        token.setUsed(true);
        otpTokenRepository.save(token);
    }

    private long minutesUntil(LocalDateTime now, LocalDateTime time) {
        long secondsRemaining = Duration.between(now, time).getSeconds();
        long minutes = (secondsRemaining + 59) / 60;
        return Math.max(minutes, 1);
    }
}