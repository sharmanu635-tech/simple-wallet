package com.as.simplewallet.service.impl;

import com.as.simplewallet.config.LockoutProperties;
import com.as.simplewallet.config.OtpProperties;
import com.as.simplewallet.config.TokenProperties;
import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.enums.OtpPurposeEnums;
import com.as.simplewallet.enums.TokenPurposeEnums;
import com.as.simplewallet.enums.UserStatusEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.request.*;
import com.as.simplewallet.payload.response.TokenResponseDTO;
import com.as.simplewallet.repository.RefreshTokenRepository;
import com.as.simplewallet.repository.UserRepository;
import com.as.simplewallet.service.EmailService;
import com.as.simplewallet.service.OtpService;
import com.as.simplewallet.service.PasswordService;
import com.as.simplewallet.service.VerificationTokenService;
import com.as.simplewallet.util.GenericExceptions;
import com.as.simplewallet.util.MaskUtil;
import com.as.simplewallet.util.PasswordGenerator;
import com.as.simplewallet.util.PasswordPolicyValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

// Every method here is all-or-nothing (rollbackFor = Exception.class). The token is always
// checked first, and the new password rules after it. When a rule fails, everything is rolled
// back, so the token is not used up and the user can try again.
@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordServiceImpl implements PasswordService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordPolicyValidator passwordPolicyValidator;
    private final PasswordGenerator passwordGenerator;
    private final OtpService otpService;
    private final VerificationTokenService verificationTokenService;
    private final EmailService emailService;
    private final LockoutProperties lockoutProperties;
    private final TokenProperties tokenProperties;
    private final OtpProperties otpProperties;

    // ---------- temporary password (register and admin reset) ----------

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserEntity issueTemporaryPassword(UserEntity user) throws WalletException {
        String temporaryPassword = passwordGenerator.generate();
        // a safety net: the temporary password must follow the policy like every other password
        passwordPolicyValidator.enforce(temporaryPassword);

        user.setPassword(passwordEncoder.encode(temporaryPassword));
        user.setPasswordChangeRequired(true);
        user.setRemainingLoginAttempts(lockoutProperties.getMaxLoginAttempts());
        user.setLockedAt(null);
        UserEntity saved = userRepository.save(user);

        // the user is logged out everywhere and must do the first login again
        refreshTokenRepository.revokeAllByUser(saved);

        String token = verificationTokenService.issue(saved, TokenPurposeEnums.FIRST_LOGIN);

        // for local development only: keep log-in-console false everywhere else
        if (otpProperties.isLogInConsole()) {
            log.info("[DEV ONLY] Temporary password for {}: {}  |  first login token: {}",
                    MaskUtil.mobile(saved.getMobileNumber()), temporaryPassword, token);
        }

        // the email is the last thing we do
        emailService.sendTemporaryPasswordEmail(saved.getEmail(), saved.getFirstName(),
                temporaryPassword, token, tokenProperties.getFirstLoginExpiryHours());

        return saved;
    }

    // ---------- first login ----------

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void firstLoginChangePassword(FirstLoginChangePasswordRequestDTO requestDTO)
            throws WalletException {
        // an unknown user, a blocked user and a user who has no change to make all get the
        // same answer as a wrong token
        UserEntity user = userRepository.findByIdentifier(requestDTO.getIdentifier())
                .filter(found -> found.getStatus() == UserStatusEnums.ACTIVE)
                .filter(UserEntity::isPasswordChangeRequired)
                .orElseThrow(GenericExceptions::invalidToken);

        // the token is checked first, so nobody can test passwords without it
        verificationTokenService.consume(user, TokenPurposeEnums.FIRST_LOGIN, requestDTO.getToken());

        checkNewPassword(user, requestDTO.getNewPassword(), requestDTO.getConfirmPassword());
        applyNewPassword(user, requestDTO.getNewPassword());
    }

    // ---------- forgot password ----------

    // Step 1: email or mobile number, and the OTP is sent. The answer is the same whether the
    // account exists or not, so nobody can find out who is registered.
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void forgotPassword(ForgotPasswordRequestDTO requestDTO) throws WalletException {
        Optional<UserEntity> optionalUser = findActiveByIdentifier(requestDTO.getIdentifier());
        if (optionalUser.isEmpty()) {
            return;
        }

        try {
            otpService.issue(optionalUser.get(), OtpPurposeEnums.FORGOT_PASSWORD);
        } catch (WalletException e) {
            // the resend limits are only logged here, because showing them would reveal
            // that the account exists
            log.warn("Forgot password OTP was not sent for {}: {}",
                    MaskUtil.mobile(optionalUser.get().getMobileNumber()), e.getMessage());
        }
    }

    // Step 2: the OTP is checked, and the UUID token comes back
    @Override
    @Transactional(rollbackFor = Exception.class)
    public TokenResponseDTO verifyForgotPasswordOtp(VerifyOtpRequestDTO requestDTO) throws WalletException {
        UserEntity user = findActiveByIdentifier(requestDTO.getIdentifier())
                .orElseThrow(GenericExceptions::invalidOtp);

        otpService.verify(user, OtpPurposeEnums.FORGOT_PASSWORD, requestDTO.getOtp());

        String token = verificationTokenService.issue(user, TokenPurposeEnums.FORGOT_PASSWORD);
        return TokenResponseDTO.builder().token(token).build();
    }

    // Step 3: the token and the new password
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(ResetPasswordRequestDTO requestDTO) throws WalletException {
        UserEntity user = findActiveByIdentifier(requestDTO.getIdentifier())
                .orElseThrow(GenericExceptions::invalidToken);

        verificationTokenService.consume(user, TokenPurposeEnums.FORGOT_PASSWORD, requestDTO.getToken());

        checkNewPassword(user, requestDTO.getNewPassword(), requestDTO.getConfirmPassword());
        applyNewPassword(user, requestDTO.getNewPassword());
    }

    // ---------- change password (the user is logged in) ----------

    // Step 1: the OTP is sent to the email of the logged-in user
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void requestChangePasswordOtp(String mobileNumber) throws WalletException {
        otpService.issue(findUser(mobileNumber), OtpPurposeEnums.CHANGE_PASSWORD);
    }

    // Step 2: the OTP is checked, and the UUID token comes back
    @Override
    @Transactional(rollbackFor = Exception.class)
    public TokenResponseDTO verifyChangePasswordOtp(String mobileNumber, ChangePasswordOtpRequestDTO requestDTO)
            throws WalletException {
        UserEntity user = findUser(mobileNumber);

        otpService.verify(user, OtpPurposeEnums.CHANGE_PASSWORD, requestDTO.getOtp());

        String token = verificationTokenService.issue(user, TokenPurposeEnums.CHANGE_PASSWORD);
        return TokenResponseDTO.builder().token(token).build();
    }

    // Step 3: the token, the current password and the new password
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(String mobileNumber, ChangePasswordRequestDTO requestDTO)
            throws WalletException {
        UserEntity user = findUser(mobileNumber);

        verificationTokenService.consume(user, TokenPurposeEnums.CHANGE_PASSWORD, requestDTO.getToken());

        if (!passwordEncoder.matches(requestDTO.getCurrentPassword(), user.getPassword())) {
            throw GenericExceptions.currentPasswordIncorrect();
        }

        checkNewPassword(user, requestDTO.getNewPassword(), requestDTO.getConfirmPassword());
        applyNewPassword(user, requestDTO.getNewPassword());
    }

    // ---------- helpers ----------

    private Optional<UserEntity> findActiveByIdentifier(String identifier) {
        return userRepository.findByIdentifier(identifier)
                .filter(found -> found.getStatus() == UserStatusEnums.ACTIVE);
    }

    private UserEntity findUser(String mobileNumber) throws WalletException {
        return userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> GenericExceptions.userNotFound(MaskUtil.mobile(mobileNumber)));
    }

    // the rules every new password must follow, in every flow
    private void checkNewPassword(UserEntity user, String newPassword, String confirmPassword)
            throws WalletException {
        if (!newPassword.equals(confirmPassword)) {
            throw GenericExceptions.passwordMismatch();
        }

        passwordPolicyValidator.enforce(newPassword);

        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw GenericExceptions.newPasswordSameAsCurrent();
        }
    }

    // saves the new password, and the user is logged out of every device
    private void applyNewPassword(UserEntity user, String newPassword) {
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordChangeRequired(false);
        user.setRemainingLoginAttempts(lockoutProperties.getMaxLoginAttempts());
        user.setLockedAt(null);
        userRepository.save(user);

        refreshTokenRepository.revokeAllByUser(user);

        emailService.sendPasswordChangedAlert(user.getEmail(), user.getFirstName());
    }
}