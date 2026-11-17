package com.as.simplewallet.payload.response;

import com.as.simplewallet.enums.CouponRewardTypeEnums;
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
public class CouponClaimResponseDTO {

    private String couponCode;
    private CouponRewardTypeEnums rewardType;
    private BigDecimal cashbackAmount;
    private Integer points;
    // if cashback(empty when the coupon give points)
    private String referenceNo;
}