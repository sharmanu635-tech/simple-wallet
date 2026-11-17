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
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CouponResponseDTO {

    private Integer couponId;
    private String code;
    private String description;
    private CouponRewardTypeEnums rewardType;
    private CouponValueTypeEnums valueType;
    private BigDecimal rewardValue;
    private BigDecimal capAmount;
    private BigDecimal minAmount;
    private LocalDate startDate;
    private LocalDate expiryDate;
    private Integer totalUsageLimit;
    private Integer perUserLimit;
    private Integer usedCount;
    private TransactionTypeEnums applicableType;
    private boolean standalone;
    private boolean active;
    private LocalDateTime createdAt;
}