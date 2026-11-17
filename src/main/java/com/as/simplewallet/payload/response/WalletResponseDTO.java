package com.as.simplewallet.payload.response;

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
public class WalletResponseDTO {

    private String mobileNumber;
    private BigDecimal balance;
    private Integer rewardPoints;
    private boolean active;
    // the low-balance alert amount
    private BigDecimal lowBalanceThreshold;
}