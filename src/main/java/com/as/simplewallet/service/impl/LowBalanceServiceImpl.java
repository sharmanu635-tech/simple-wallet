package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.WalletEntity;
import com.as.simplewallet.repository.WalletRepository;
import com.as.simplewallet.service.EmailService;
import com.as.simplewallet.service.LowBalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class LowBalanceServiceImpl implements LowBalanceService {

    private final WalletRepository walletRepository;
    private final EmailService emailService;

    @Override
    public void check(WalletEntity wallet) {
        BigDecimal threshold = wallet.getLowBalanceThreshold();
        if (threshold == null) {
            return;
        }

        boolean below = wallet.getBalance().compareTo(threshold) < 0;
        boolean alreadySent = wallet.isLowBalanceAlertSent();

        if (below && !alreadySent) {
            wallet.setLowBalanceAlertSent(true);
            walletRepository.save(wallet);

            sendAfterCommit(wallet.getUser().getEmail(), wallet.getUser().getFirstName(),
                    wallet.getBalance(), threshold);
        } else if (!below && alreadySent) {
            // the balance recovered, so the next fall below the amount sends a new alert
            wallet.setLowBalanceAlertSent(false);
            walletRepository.save(wallet);
        }
    }

    // The email goes out only after the database transaction is saved. When the payment
    // fails and is rolled back, no email is sent.
    private void sendAfterCommit(String email, String name, BigDecimal balance, BigDecimal threshold) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    emailService.sendLowBalanceAlert(email, name, balance, threshold);
                }
            });
        } else {
            emailService.sendLowBalanceAlert(email, name, balance, threshold);
        }
    }
}