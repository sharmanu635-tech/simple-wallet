package com.as.simplewallet.payload.request;

import com.as.simplewallet.enums.CouponRewardTypeEnums;
import com.as.simplewallet.enums.CouponValueTypeEnums;
import com.as.simplewallet.enums.TransactionTypeEnums;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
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
public class CouponRequestDTO {

    // the code of an existing coupon cannot be changed, it is ignored on update
    @NotBlank(message = "Coupon code is required")
    @Pattern(regexp = "[A-Za-z0-9_-]{3,30}",
            message = "Coupon code must be 3 to 30 letters, digits, - or _")
    private String code;

    @Size(max = 255, message = "Description must be at most 255 characters")
    private String description;

    @NotNull(message = "Reward type is required")
    private CouponRewardTypeEnums rewardType;

    @NotNull(message = "Value type is required")
    private CouponValueTypeEnums valueType;

    @NotNull(message = "Reward value is required")
    @DecimalMin(value = "0.01", message = "Reward value must be above zero")
    @Digits(integer = 12, fraction = 2, message = "Reward value can have at most 2 decimal places")
    private BigDecimal rewardValue;

    // only for a PERCENTAGE coupon
    @Digits(integer = 12, fraction = 2, message = "Cap can have at most 2 decimal places")
    private BigDecimal capAmount;

    @NotNull(message = "Minimum amount is required")
    @DecimalMin(value = "0.00", message = "Minimum amount cannot be negative")
    @Digits(integer = 12, fraction = 2, message = "Minimum amount can have at most 2 decimal places")
    private BigDecimal minAmount;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "Expiry date is required")
    private LocalDate expiryDate;

    @NotNull(message = "Total usage limit is required")
    @Min(value = 1, message = "Total usage limit must be at least 1")
    private Integer totalUsageLimit;

    @NotNull(message = "Per user limit is required")
    @Min(value = 1, message = "Per user limit must be at least 1")
    private Integer perUserLimit;

    // LOAD for a coupon used with a load, empty for a standalone coupon
    private TransactionTypeEnums applicableType;

    @NotNull(message = "Standalone is required")
    private Boolean standalone;

    @NotNull(message = "Active is required")
    private Boolean active;
}