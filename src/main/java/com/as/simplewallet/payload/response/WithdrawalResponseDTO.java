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
public class WithdrawalResponseDTO {

    private Integer withdrawalId;
    private String referenceNo;
    private String bankName;
    private String accountHolderName;
    // masked, only the last 4 digits are shown
    private String accountNumber;
    private BigDecimal amount;
    private BigDecimal feeAmount;
    private BigDecimal totalAmount;
    private WithdrawalStatusEnums status;
    private String rejectionReason;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;
}