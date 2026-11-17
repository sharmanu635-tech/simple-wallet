package com.as.simplewallet.payload.response;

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
public class RewardRuleResponseDTO {

    private Integer ruleId;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private Integer points;
    private boolean active;
    private LocalDateTime createdAt;
}