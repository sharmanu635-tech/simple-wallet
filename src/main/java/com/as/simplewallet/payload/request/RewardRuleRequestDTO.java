package com.as.simplewallet.payload.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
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
public class RewardRuleRequestDTO {

    @NotNull(message = "Minimum amount is required")
    @DecimalMin(value = "0.00", message = "Minimum amount cannot be negative")
    @Digits(integer = 12, fraction = 2, message = "Minimum amount can have at most 2 decimal places")
    private BigDecimal minAmount;

    @NotNull(message = "Maximum amount is required")
    @DecimalMin(value = "0.00", message = "Maximum amount cannot be negative")
    @Digits(integer = 12, fraction = 2, message = "Maximum amount can have at most 2 decimal places")
    private BigDecimal maxAmount;

    // checked in the service, so the error is RWD004
    @NotNull(message = "Points are required")
    private Integer points;

    @NotNull(message = "Active is required")
    private Boolean active;
}