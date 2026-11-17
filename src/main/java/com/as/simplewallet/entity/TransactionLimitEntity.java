package com.as.simplewallet.entity;

import com.as.simplewallet.enums.TransactionTypeEnums;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "transaction_limits")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionLimitEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer limitId;

    @Enumerated(EnumType.STRING)
    @Column(unique = true, nullable = false)
    private TransactionTypeEnums type;

    // the smallest and the biggest amount of one transaction
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal minAmount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal maxAmount;

    // the total a wallet may send in one day and in one month
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal dailyLimit;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal monthlyLimit;
}