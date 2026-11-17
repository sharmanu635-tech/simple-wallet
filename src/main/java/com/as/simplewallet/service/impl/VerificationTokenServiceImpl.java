package com.as.simplewallet.service.impl;

import com.as.simplewallet.config.TokenProperties;
import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.entity.VerificationTokenEntity;
import com.as.simplewallet.enums.TokenPurposeEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.repository.VerificationTokenRepository;
import com.as.simplewallet.service.VerificationTokenService;
import com.as.simplewallet.util.GenericExceptions;
import com.as.simplewallet.util.HashUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class VerificationTokenServiceImpl implements VerificationTokenService {

    private final VerificationTokenRepository verificationTokenRepository;
    private final TokenProperties tokenProperties;

    @Override
    @Transactional
    public String issue(UserEntity user, TokenPurposeEnums purpose) {
        verificationTokenRepository.invalidateOld(user, purpose);

        String plainToken = HashUtil.newUuidToken();

        // the first login token lives longer, because the user may not log in right away
        Duration validFor = purpose == TokenPurposeEnums.FIRST_LOGIN
                ? Duration.ofHours(tokenProperties.getFirstLoginExpiryHours())
                : Duration.ofMinutes(tokenProperties.getExpiryMinutes());

        verificationTokenRepository.save(VerificationTokenEntity.builder()
                .user(user)
                .purpose(purpose)
                .tokenHash(HashUtil.sha256(plainToken))
                .expiresAt(LocalDateTime.now().plus(validFor))
                .build());

        return plainToken;
    }

    @Override
    @Transactional
    public void consume(UserEntity user, TokenPurposeEnums purpose, String token) throws WalletException {
        VerificationTokenEntity stored = verificationTokenRepository
                .findByTokenHash(HashUtil.sha256(token.trim()))
                .orElseThrow(GenericExceptions::invalidToken);

        // a wrong user, a wrong purpose and a used token all give the same answer
        boolean sameUser = stored.getUser().getUserId().equals(user.getUserId());
        if (!sameUser || stored.getPurpose() != purpose || stored.isUsed()) {
            throw GenericExceptions.invalidToken();
        }

        if (LocalDateTime.now().isAfter(stored.getExpiresAt())) {
            throw GenericExceptions.tokenExpired();
        }

        stored.setUsed(true);
        verificationTokenRepository.save(stored);
    }
}