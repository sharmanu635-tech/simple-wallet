package com.as.simplewallet.entity;

import com.as.simplewallet.enums.TransactionStatusEnums;
import com.as.simplewallet.enums.TransactionTypeEnums;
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
@Table(name = "wallet_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WalletTransactionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer transactionId;

    @Column(unique = true, nullable = false)
    private String referenceNo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionTypeEnums type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatusEnums status;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    // the fee charged(0 when there is no fee)
    @Column(nullable = false, precision = 19, scale = 2)
    @Builder.Default
    private BigDecimal feeAmount = BigDecimal.ZERO;

    // empty when money comes from outside the wallet system (for example a load)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_wallet_id")
    private WalletEntity senderWallet;

    // empty when money leaves the wallet system (for example a bank withdrawal)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_wallet_id")
    private WalletEntity receiverWallet;

    @Column(length = 100)
    private String remarks;

    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}