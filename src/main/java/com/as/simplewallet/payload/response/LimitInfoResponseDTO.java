package com.as.simplewallet.payload.response;

import com.as.simplewallet.enums.TransactionTypeEnums;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LimitInfoResponseDTO {

    private TransactionTypeEnums type;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private BigDecimal dailyLimit;
    private BigDecimal dailyUsed;
    private BigDecimal dailyRemaining;
    private BigDecimal monthlyLimit;
    private BigDecimal monthlyUsed;
    private BigDecimal monthlyRemaining;
}