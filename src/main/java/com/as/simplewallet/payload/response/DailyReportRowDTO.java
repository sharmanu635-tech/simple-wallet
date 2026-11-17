package com.as.simplewallet.payload.response;

import com.as.simplewallet.enums.TransactionTypeEnums;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyReportRowDTO {

    private LocalDate date;
    private TransactionTypeEnums type;
    private long count;
    private BigDecimal totalAmount;
}