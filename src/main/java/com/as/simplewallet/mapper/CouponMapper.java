package com.as.simplewallet.mapper;

import com.as.simplewallet.entity.CouponEntity;
import com.as.simplewallet.entity.CouponUsageEntity;
import com.as.simplewallet.payload.response.AvailableCouponResponseDTO;
import com.as.simplewallet.payload.response.CouponResponseDTO;
import com.as.simplewallet.payload.response.CouponUsageResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CouponMapper {

    CouponResponseDTO toResponse(CouponEntity coupon);

    List<CouponResponseDTO> toResponseList(List<CouponEntity> coupons);

    AvailableCouponResponseDTO toAvailableResponse(CouponEntity coupon);

    List<AvailableCouponResponseDTO> toAvailableResponseList(List<CouponEntity> coupons);

    @Mapping(target = "couponCode", source = "coupon.code")
    @Mapping(target = "description", source = "coupon.description")
    @Mapping(target = "rewardType", source = "coupon.rewardType")
    @Mapping(target = "referenceNo", source = "transaction.referenceNo")
    CouponUsageResponseDTO toUsageResponse(CouponUsageEntity usage);

    List<CouponUsageResponseDTO> toUsageResponseList(List<CouponUsageEntity> usages);
}