package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.LedgerEntryEntity;
import com.as.simplewallet.entity.WalletEntity;
import com.as.simplewallet.entity.WalletTransactionEntity;
import com.as.simplewallet.enums.EntryPurposeEnums;
import com.as.simplewallet.enums.EntryTypeEnums;
import com.as.simplewallet.repository.LedgerEntryRepository;
import com.as.simplewallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class LedgerPoster {

    private final WalletRepository walletRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    // takes money out of the wallet and writes the ledger entry
    public void debit(WalletEntity wallet, WalletTransactionEntity transaction, BigDecimal amount,
                      EntryPurposeEnums purpose) {
        wallet.setBalance(wallet.getBalance().subtract(amount));
        walletRepository.save(wallet);
        saveEntry(wallet, transaction, EntryTypeEnums.DEBIT, amount, purpose);
    }

    // adds money to the wallet and writes the ledger entry
    public void credit(WalletEntity wallet, WalletTransactionEntity transaction, BigDecimal amount,
                       EntryPurposeEnums purpose) {
        wallet.setBalance(wallet.getBalance().add(amount));
        walletRepository.save(wallet);
        saveEntry(wallet, transaction, EntryTypeEnums.CREDIT, amount, purpose);
    }

    private void saveEntry(WalletEntity wallet, WalletTransactionEntity transaction, EntryTypeEnums entryType,
                           BigDecimal amount, EntryPurposeEnums purpose) {
        ledgerEntryRepository.save(LedgerEntryEntity.builder()
                .transaction(transaction)
                .wallet(wallet)
                .entryType(entryType)
                .purpose(purpose)
                .amount(amount)
                .balanceAfter(wallet.getBalance())
                .build());
    }
}