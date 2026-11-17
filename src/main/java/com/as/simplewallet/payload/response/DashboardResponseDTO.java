package com.as.simplewallet.payload.response;

import com.as.simplewallet.payload.response.StatementEntryResponseDTO;
import com.as.simplewallet.payload.response.AvailableCouponResponseDTO;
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
public class DashboardResponseDTO {

    private String firstName;
    private String lastName;
    private String mobileNumber;
    private BigDecimal balance;
    private Integer rewardPoints;
    // the latest 5 entries/transactions
    private List<StatementEntryResponseDTO> recentTransactions;
    // the coupons that are active today and not used up
    private List<AvailableCouponResponseDTO> availableCoupons;
}