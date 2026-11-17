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
public class MonthlySummaryResponseDTO {

    private String month;
    private BigDecimal totalIn;
    private BigDecimal totalOut;
    private BigDecimal totalFees;
}