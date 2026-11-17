package com.as.simplewallet.payload.response;

import com.as.simplewallet.enums.WithdrawalStatusEnums;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminWithdrawalResponseDTO {

    private Integer withdrawalId;
    private String referenceNo;
    private String userName;
    private String userMobileNumber;
    private String bankName;
    private String accountHolderName;
    private String accountNumber;
    private BigDecimal amount;
    private BigDecimal feeAmount;
    private BigDecimal totalAmount;
    private WithdrawalStatusEnums status;
    private String rejectionReason;
    private String reviewedByName;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;
}