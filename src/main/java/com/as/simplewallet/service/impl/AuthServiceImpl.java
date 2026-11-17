package com.as.simplewallet.service.impl;

import com.as.simplewallet.config.LockoutProperties;
import com.as.simplewallet.entity.BlacklistedTokenEntity;
import com.as.simplewallet.entity.KnownDeviceEntity;
import com.as.simplewallet.entity.RefreshTokenEntity;
import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.enums.UserRoleEnums;
import com.as.simplewallet.enums.UserStatusEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.mapper.UserMapper;
import com.as.simplewallet.payload.request.LoginRequestDTO;
import com.as.simplewallet.payload.response.LoginResponseDTO;
import com.as.simplewallet.payload.request.RefreshTokenRequestDTO;
import com.as.simplewallet.payload.request.RegisterRequestDTO;
import com.as.simplewallet.payload.response.UserResponseDTO;
import com.as.simplewallet.repository.BlacklistedTokenRepository;
import com.as.simplewallet.repository.KnownDeviceRepository;
import com.as.simplewallet.repository.RefreshTokenRepository;
import com.as.simplewallet.repository.UserRepository;
import com.as.simplewallet.service.AuthService;
import com.as.simplewallet.service.EmailService;
import com.as.simplewallet.service.PasswordService;
import com.as.simplewallet.util.GenericExceptions;
import com.as.simplewallet.util.HashUtil;
import com.as.simplewallet.util.JwtUtil;
import com.as.simplewallet.util.MaskUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.as.simplewallet.entity.WalletEntity;
import com.as.simplewallet.repository.WalletRepository;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final int MAX_DEVICE_TEXT = 200;

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final BlacklistedTokenRepository blacklistedTokenRepository;
    private final KnownDeviceRepository knownDeviceRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;
    private final PasswordService passwordService;
    private final LockoutProperties lockoutProperties;
    private final UserMapper userMapper;
    private final WalletRepository walletRepository;

    @Value("${jwt.refresh-expiration-days}")
    private int refreshExpirationDays;

    // ---------- register ----------

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserResponseDTO register(RegisterRequestDTO requestDTO) throws WalletException {
        String mobileNumber = requestDTO.getMobileNumber().trim();
        String email = requestDTO.getEmail().trim().toLowerCase();

        if (userRepository.existsByMobileNumber(mobileNumber)) {
            throw GenericExceptions.mobileNumberAlreadyRegistered(mobileNumber);
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw GenericExceptions.emailAlreadyRegistered(email);
        }

        // There is no password here: issueTemporaryPassword gives the user a temporary one,
        // saves the user, and emails the password and the first login token.
        UserEntity user = UserEntity.builder()
                .mobileNumber(mobileNumber)
                .email(email)
                .firstName(requestDTO.getFirstName().trim())
                .lastName(requestDTO.getLastName().trim())
                .role(UserRoleEnums.USER)
                .status(UserStatusEnums.ACTIVE)
                .remainingLoginAttempts(lockoutProperties.getMaxLoginAttempts())
                .remainingPinAttempts(lockoutProperties.getMaxPinAttempts())
                .build();

        UserEntity saved = passwordService.issueTemporaryPassword(user);

        // every user gets a wallet at registration, so they can receive money at once
        walletRepository.save(WalletEntity.builder().user(saved).build());

        return userMapper.toResponse(saved);
    }

    // ---------- login ----------

    // Note: no rollbackFor on purpose. When a checked WalletException is thrown, the wrong
    // password attempt that was counted before it is still saved.
    @Override
    @Transactional
    public LoginResponseDTO login(LoginRequestDTO requestDTO) throws WalletException {
        // an unknown user and a wrong password give the same answer
        UserEntity user = userRepository.findByIdentifier(requestDTO.getIdentifier())
                .orElseThrow(GenericExceptions::invalidCredentials);

        if (user.getStatus() == UserStatusEnums.BLOCKED) {
            throw GenericExceptions.accountBlocked();
        }

        LocalDateTime now = LocalDateTime.now();

        if (user.getLockedAt() != null) {
            LocalDateTime unlockTime = user.getLockedAt().plusMinutes(lockoutProperties.getLoginLockMinutes());
            if (now.isBefore(unlockTime)) {
                throw GenericExceptions.accountLocked(minutesUntil(now, unlockTime));
            }
            // the lock time is over
            user.setLockedAt(null);
            user.setRemainingLoginAttempts(lockoutProperties.getMaxLoginAttempts());
        }

        if (!passwordEncoder.matches(requestDTO.getPassword(), user.getPassword())) {
            int remaining = remainingLoginAttempts(user) - 1;
            user.setRemainingLoginAttempts(remaining);

            if (remaining <= 0) {
                user.setLockedAt(now);
                userRepository.save(user);
                throw GenericExceptions.accountLocked(lockoutProperties.getLoginLockMinutes());
            }

            userRepository.save(user);
            throw GenericExceptions.invalidCredentials();
        }

        user.setRemainingLoginAttempts(lockoutProperties.getMaxLoginAttempts());
        user.setLockedAt(null);
        userRepository.save(user);

        // The temporary password was right, but the user must change it before anything else.
        // No tokens are given yet.
        if (user.isPasswordChangeRequired()) {
            return baseResponse(user).build();
        }

        trackDevice(user, requestDTO.getDeviceId(), requestDTO.getDeviceName());

        return buildLoginResponse(user);
    }

    // ---------- refresh ----------

    // Gives a new access token and a new refresh token. The old refresh token is used up
    // (rotation), so each refresh token works only once.
    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginResponseDTO refresh(RefreshTokenRequestDTO requestDTO) throws WalletException {
        RefreshTokenEntity stored = refreshTokenRepository
                .findByTokenHash(HashUtil.sha256(requestDTO.getRefreshToken().trim()))
                .orElseThrow(GenericExceptions::invalidRefreshToken);

        if (stored.isRevoked() || LocalDateTime.now().isAfter(stored.getExpiresAt())) {
            throw GenericExceptions.invalidRefreshToken();
        }

        UserEntity user = stored.getUser();
        if (user.getStatus() != UserStatusEnums.ACTIVE || user.isPasswordChangeRequired()) {
            throw GenericExceptions.invalidRefreshToken();
        }

        stored.setRevoked(true);
        refreshTokenRepository.save(stored);

        return buildLoginResponse(user);
    }

    // ---------- logout ----------

    // Revokes the refresh token and blacklists the access token until it would expire.
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logout(String mobileNumber, String accessToken, RefreshTokenRequestDTO requestDTO)
            throws WalletException {
        UserEntity user = userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> GenericExceptions.userNotFound(MaskUtil.mobile(mobileNumber)));

        // only the user's own refresh token can be revoked here
        refreshTokenRepository.findByTokenHash(HashUtil.sha256(requestDTO.getRefreshToken().trim()))
                .filter(stored -> stored.getUser().getUserId().equals(user.getUserId()))
                .ifPresent(stored -> {
                    stored.setRevoked(true);
                    refreshTokenRepository.save(stored);
                });

        String accessTokenHash = HashUtil.sha256(accessToken);
        if (!blacklistedTokenRepository.existsByTokenHash(accessTokenHash)) {
            blacklistedTokenRepository.save(BlacklistedTokenEntity.builder()
                    .tokenHash(accessTokenHash)
                    .expiresAt(jwtUtil.extractExpiry(accessToken))
                    .build());
        }

        // a logged-out token that has expired anyway no longer needs to be remembered
        blacklistedTokenRepository.deleteExpired(LocalDateTime.now());
    }

    // ---------- helpers ----------

    // the common part of a login response
    private LoginResponseDTO.LoginResponseDTOBuilder baseResponse(UserEntity user) {
        return LoginResponseDTO.builder()
                .userId(user.getUserId())
                .mobileNumber(user.getMobileNumber())
                .email(user.getEmail())
                .role(user.getRole())
                .adminRole(user.getAdminRole())
                .status(user.getStatus())
                .passwordChangeRequired(user.isPasswordChangeRequired());
    }

    // the response with the access token and a new refresh token
    private LoginResponseDTO buildLoginResponse(UserEntity user) {
        return baseResponse(user)
                .token(jwtUtil.generateToken(user.getMobileNumber()))
                .refreshToken(createRefreshToken(user))
                .build();
    }

    // the plain token goes to the user once, and only its hash is saved
    private String createRefreshToken(UserEntity user) {
        String plainToken = HashUtil.randomToken();

        refreshTokenRepository.save(RefreshTokenEntity.builder()
                .user(user)
                .tokenHash(HashUtil.sha256(plainToken))
                .expiresAt(LocalDateTime.now().plusDays(refreshExpirationDays))
                .build());

        return plainToken;
    }

    // Remembers the device. A login from a new device sends an alert email. The very first
    // device of an account does not send one, because every account has to start somewhere.
    private void trackDevice(UserEntity user, String deviceId, String deviceName) {
        String deviceKey = cut(deviceId);
        String label = cut(deviceName);
        if (deviceKey == null) {
            deviceKey = label != null ? label : "unknown";
        }
        if (label == null) {
            label = "an unknown device";
        }

        String deviceHash = HashUtil.sha256(deviceKey);
        LocalDateTime now = LocalDateTime.now();

        Optional<KnownDeviceEntity> known = knownDeviceRepository.findByUserAndDeviceHash(user, deviceHash);
        if (known.isPresent()) {
            known.get().setLastLoginAt(now);
            knownDeviceRepository.save(known.get());
            return;
        }

        boolean firstDevice = !knownDeviceRepository.existsByUser(user);

        knownDeviceRepository.save(KnownDeviceEntity.builder()
                .user(user)
                .deviceHash(deviceHash)
                .deviceName(label)
                .lastLoginAt(now)
                .build());

        if (!firstDevice) {
            emailService.sendNewLoginAlert(user.getEmail(), user.getFirstName(), label, now);
        }
    }

    private String cut(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String value = text.trim();
        return value.length() > MAX_DEVICE_TEXT ? value.substring(0, MAX_DEVICE_TEXT) : value;
    }

    private int remainingLoginAttempts(UserEntity user) {
        return user.getRemainingLoginAttempts() != null
                ? user.getRemainingLoginAttempts()
                : lockoutProperties.getMaxLoginAttempts();
    }

    private long minutesUntil(LocalDateTime now, LocalDateTime unlockTime) {
        long secondsRemaining = Duration.between(now, unlockTime).getSeconds();
        long minutes = (secondsRemaining + 59) / 60;
        return Math.max(minutes, 1);
    }
}