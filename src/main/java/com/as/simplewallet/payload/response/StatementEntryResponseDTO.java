package com.as.simplewallet.payload.response;

import com.as.simplewallet.enums.EntryPurposeEnums;
import com.as.simplewallet.enums.EntryTypeEnums;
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
public class StatementEntryResponseDTO {

    private String referenceNo;
    private TransactionTypeEnums transactionType;
    private TransactionStatusEnums status;
    private EntryTypeEnums entryType;
    // PRINCIPAL for the payment, FEE for the fee entry, REFUND for a returned withdrawal
    private EntryPurposeEnums purpose;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private String remarks;
    private LocalDateTime createdAt;
}