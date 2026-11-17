package com.as.simplewallet.payload.response;

import com.as.simplewallet.payload.response.StatementEntryResponseDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminUserDetailResponseDTO {

    private AdminUserResponseDTO user;
    private boolean pinSet;
    private boolean hasWallet;
    private boolean walletActive;
    private BigDecimal balance;
    private Integer rewardPoints;
    // the latest 5 entries/transactions
    private List<StatementEntryResponseDTO> recentTransactions;
}