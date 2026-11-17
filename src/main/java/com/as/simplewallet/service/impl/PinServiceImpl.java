package com.as.simplewallet.service.impl;

import com.as.simplewallet.config.LockoutProperties;
import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.request.ChangePinRequestDTO;
import com.as.simplewallet.payload.request.ResetPinRequestDTO;
import com.as.simplewallet.payload.request.SetPinRequestDTO;
import com.as.simplewallet.repository.UserRepository;
import com.as.simplewallet.service.EmailService;
import com.as.simplewallet.service.PinService;
import com.as.simplewallet.util.GenericExceptions;
import com.as.simplewallet.util.MaskUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PinServiceImpl implements PinService {

    private static final String PIN_PATTERN = "\\d{4}";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final LockoutProperties lockoutProperties;
    private final EmailService emailService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setPin(String mobileNumber, SetPinRequestDTO requestDTO) throws WalletException {
        UserEntity user = findUser(mobileNumber);

        validateNewPin(requestDTO.getPin(), requestDTO.getConfirmPin());

        if (user.getPinHash() != null) {
            throw GenericExceptions.pinAlreadySet();
        }

        user.setPinHash(passwordEncoder.encode(requestDTO.getPin()));
        clearPinLock(user);
        userRepository.save(user);
    }

    // No rollbackFor on purpose: when a checked WalletException is thrown, the wrong PIN
    // attempt that was counted before it is still saved.
    @Override
    @Transactional
    public void changePin(String mobileNumber, ChangePinRequestDTO requestDTO) throws WalletException {
        UserEntity user = findUser(mobileNumber);

        validateNewPin(requestDTO.getNewPin(), requestDTO.getConfirmPin());

        checkPin(user, requestDTO.getCurrentPin());

        if (requestDTO.getCurrentPin().equals(requestDTO.getNewPin())) {
            throw GenericExceptions.pinSameAsCurrent();
        }

        user.setPinHash(passwordEncoder.encode(requestDTO.getNewPin()));
        userRepository.save(user);

        emailService.sendPinChangedAlert(user.getEmail(), user.getFirstName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPin(String mobileNumber, ResetPinRequestDTO requestDTO) throws WalletException {
        UserEntity user = findUser(mobileNumber);

        validateNewPin(requestDTO.getNewPin(), requestDTO.getConfirmPin());

        if (!passwordEncoder.matches(requestDTO.getPassword(), user.getPassword())) {
            throw GenericExceptions.currentPasswordIncorrect();
        }

        // a reset also lifts a PIN lock
        user.setPinHash(passwordEncoder.encode(requestDTO.getNewPin()));
        clearPinLock(user);
        userRepository.save(user);

        emailService.sendPinChangedAlert(user.getEmail(), user.getFirstName());
    }

    // Runs in its own transaction, so wrong attempts stay saved even when the money
    // transaction that called it is rolled back.
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void verifyPin(String mobileNumber, String pin) throws WalletException {
        UserEntity user = findUser(mobileNumber);
        checkPin(user, pin);
    }

    // ---------- helpers ----------

    private UserEntity findUser(String mobileNumber) throws WalletException {
        return userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> GenericExceptions.userNotFound(MaskUtil.mobile(mobileNumber)));
    }

    private void validateNewPin(String pin, String confirmPin) throws WalletException {
        if (pin == null || !pin.matches(PIN_PATTERN)) {
            throw GenericExceptions.invalidPinFormat();
        }
        if (!pin.equals(confirmPin)) {
            throw GenericExceptions.pinMismatch();
        }
    }

    // checks the PIN, counts a wrong try, and locks the PIN after too many wrong tries
    private void checkPin(UserEntity user, String pin) throws WalletException {
        if (user.getPinHash() == null) {
            throw GenericExceptions.pinNotSet();
        }

        LocalDateTime now = LocalDateTime.now();

        if (user.getPinLockedAt() != null) {
            LocalDateTime unlockTime = user.getPinLockedAt().plusMinutes(lockoutProperties.getPinLockMinutes());
            if (now.isBefore(unlockTime)) {
                throw GenericExceptions.pinLocked(minutesUntil(now, unlockTime));
            }
            // the lock time is over
            clearPinLock(user);
        }

        if (pin == null || !pin.matches(PIN_PATTERN)) {
            throw GenericExceptions.invalidPinFormat();
        }

        if (!passwordEncoder.matches(pin, user.getPinHash())) {
            int remaining = remainingAttempts(user) - 1;
            user.setRemainingPinAttempts(remaining);

            if (remaining <= 0) {
                user.setPinLockedAt(now);
                userRepository.save(user);
                throw GenericExceptions.pinLocked(lockoutProperties.getPinLockMinutes());
            }

            userRepository.save(user);
            throw GenericExceptions.incorrectPin(remaining);
        }

        // a correct PIN gives the full number of tries back
        clearPinLock(user);
        userRepository.save(user);
    }

    private int remainingAttempts(UserEntity user) {
        return user.getRemainingPinAttempts() != null
                ? user.getRemainingPinAttempts()
                : lockoutProperties.getMaxPinAttempts();
    }

    private void clearPinLock(UserEntity user) {
        user.setPinLockedAt(null);
        user.setRemainingPinAttempts(lockoutProperties.getMaxPinAttempts());
    }

    private long minutesUntil(LocalDateTime now, LocalDateTime unlockTime) {
        long secondsRemaining = Duration.between(now, unlockTime).getSeconds();
        long minutes = (secondsRemaining + 59) / 60;
        return Math.max(minutes, 1);
    }
}