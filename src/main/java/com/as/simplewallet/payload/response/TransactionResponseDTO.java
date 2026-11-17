package com.as.simplewallet.payload.response;

import com.as.simplewallet.enums.TransactionStatusEnums;
import com.as.simplewallet.enums.TransactionTypeEnums;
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
public class TransactionResponseDTO {

    private String referenceNo;
    private TransactionTypeEnums type;
    private TransactionStatusEnums status;
    private BigDecimal amount;
    private BigDecimal feeAmount;
    private String senderName;
    private String senderMobileNumber;
    private String receiverName;
    private String receiverMobileNumber;
    private String remarks;
    private LocalDateTime createdAt;
    private String couponCode;
    private BigDecimal cashbackAmount;
    // also the cashback has its own transaction
    private String cashbackReferenceNo;
    private Integer bonusPoints;
}