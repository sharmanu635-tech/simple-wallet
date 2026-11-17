package com.as.simplewallet.entity;

import com.as.simplewallet.enums.EntryPurposeEnums;
import com.as.simplewallet.enums.EntryTypeEnums;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ledger_entries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LedgerEntryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer ledgerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", nullable = false)
    private WalletTransactionEntity transaction;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_id", nullable = false)
    private WalletEntity wallet;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EntryTypeEnums entryType;

    // PRINCIPAL for the payment, FEE for the fee charged
    // REFUND when a rejected withdrawal gives the money back
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private EntryPurposeEnums purpose = EntryPurposeEnums.PRINCIPAL;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    // the wallet balance right after this entry
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balanceAfter;

    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}