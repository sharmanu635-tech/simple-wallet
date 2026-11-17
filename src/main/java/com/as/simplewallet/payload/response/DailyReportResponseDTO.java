package com.as.simplewallet.payload.response;

import com.as.simplewallet.payload.response.DailyReportRowDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyReportResponseDTO {

    private LocalDate from;
    private LocalDate to;
    private List<DailyReportRowDTO> rows;
    private long totalCount;
    private BigDecimal totalAmount;
}