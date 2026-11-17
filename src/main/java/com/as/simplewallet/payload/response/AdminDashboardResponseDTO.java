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
public class AdminDashboardResponseDTO {

    private long totalUsers;
    private BigDecimal totalMoneyInSystem;
    private long todayTransactions;
    private long pendingWithdrawals;
}