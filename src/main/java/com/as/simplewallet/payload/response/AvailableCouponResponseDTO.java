package com.as.simplewallet.payload.response;

import com.as.simplewallet.enums.CouponRewardTypeEnums;
import com.as.simplewallet.enums.CouponValueTypeEnums;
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
public class AvailableCouponResponseDTO {

    private String code;
    private String description;
    private CouponRewardTypeEnums rewardType;
    private CouponValueTypeEnums valueType;
    private BigDecimal rewardValue;
    private BigDecimal capAmount;
    private BigDecimal minAmount;
    private LocalDate expiryDate;
    private TransactionTypeEnums applicableType;
    private boolean standalone;
}