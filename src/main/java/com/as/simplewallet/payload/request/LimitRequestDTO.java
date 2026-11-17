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
public class LimitRequestDTO {

    @NotNull(message = "Minimum amount is required")
    @DecimalMin(value = "0.01", message = "Minimum amount must be above zero")
    @Digits(integer = 12, fraction = 2, message = "Minimum amount can have at most 2 decimal places")
    private BigDecimal minAmount;

    @NotNull(message = "Maximum amount is required")
    @DecimalMin(value = "0.01", message = "Maximum amount must be above zero")
    @Digits(integer = 12, fraction = 2, message = "Maximum amount can have at most 2 decimal places")
    private BigDecimal maxAmount;

    @NotNull(message = "Daily limit is required")
    @DecimalMin(value = "0.01", message = "Daily limit must be above zero")
    @Digits(integer = 12, fraction = 2, message = "Daily limit can have at most 2 decimal places")
    private BigDecimal dailyLimit;

    @NotNull(message = "Monthly limit is required")
    @DecimalMin(value = "0.01", message = "Monthly limit must be above zero")
    @Digits(integer = 12, fraction = 2, message = "Monthly limit can have at most 2 decimal places")
    private BigDecimal monthlyLimit;
}