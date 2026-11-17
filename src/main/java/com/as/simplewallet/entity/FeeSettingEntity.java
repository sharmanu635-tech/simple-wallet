package com.as.simplewallet.entity;

import com.as.simplewallet.enums.FeeTypeEnums;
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
@Table(name = "fee_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeeSettingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer feeId;

    @Enumerated(EnumType.STRING)
    @Column(unique = true, nullable = false)
    private TransactionTypeEnums type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FeeTypeEnums feeType;

    // an amount for FIXED, or a percentage (0 to 100) for PERCENTAGE
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal feeValue;

    @Builder.Default
    private boolean active = true;
}