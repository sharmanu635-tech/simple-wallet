package com.as.simplewallet.payload.response;

import com.as.simplewallet.enums.CouponRewardTypeEnums;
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
public class CouponUsageResponseDTO {

    private Integer usageId;
    private String couponCode;
    private String description;
    private CouponRewardTypeEnums rewardType;
    private BigDecimal cashbackAmount;
    private Integer points;
    private String referenceNo;
    private LocalDateTime createdAt;
}