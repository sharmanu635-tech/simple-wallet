package com.as.simplewallet.payload.request;

import com.as.simplewallet.enums.FeeTypeEnums;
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
public class FeeSettingRequestDTO {

    // FIXED or PERCENTAGE
    @NotNull(message = "Fee type is required (FIXED or PERCENTAGE)")
    private FeeTypeEnums feeType;

    // an amount for FIXED, or a percentage (0 to 100) for PERCENTAGE
    @NotNull(message = "Fee value is required")
    @DecimalMin(value = "0.00", message = "Fee value cannot be negative")
    @Digits(integer = 12, fraction = 2, message = "Fee value can have at most 2 decimal places")
    private BigDecimal feeValue;

    @NotNull(message = "Active is required")
    private Boolean active;
}