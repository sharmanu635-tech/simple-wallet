package com.as.simplewallet.payload.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class LoadMoneyRequestDTO {

    @NotNull(message = "Amount is required")
    private BigDecimal amount;

    @Size(max = 100, message = "Remarks must be at most 100 characters")
    private String remarks;

    // the code of a scheme coupon
    @Size(max = 50, message = "Coupon code must be at most 50 characters")
    private String couponCode;
}