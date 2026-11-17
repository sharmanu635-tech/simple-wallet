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
public class SendPreviewResponseDTO {

    private String receiverName;
    private String receiverMobileNumber;
    private BigDecimal amount;
    private BigDecimal feeAmount;
    // amount plus fee(total that leaves the wallet)
    private BigDecimal totalAmount;
    private BigDecimal balanceAfter;
}