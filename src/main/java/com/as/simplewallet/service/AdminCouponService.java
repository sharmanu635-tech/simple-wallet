package com.as.simplewallet.service;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.request.CouponRequestDTO;
import com.as.simplewallet.payload.response.CouponResponseDTO;
import com.as.simplewallet.payload.response.PageResponseDTO;

public interface AdminCouponService {

    CouponResponseDTO createCoupon(CouponRequestDTO requestDTO) throws WalletException;

    // all the coupons, or only the active or only the inactive ones
    PageResponseDTO<CouponResponseDTO> getCoupons(
            int page, int size, String sortBy, String sortDir, Boolean active) throws WalletException;

    CouponResponseDTO getCoupon(Integer couponId) throws WalletException;

    CouponResponseDTO updateCoupon(Integer couponId, CouponRequestDTO requestDTO) throws WalletException;

    // soft delete: the coupon is only switched off
    void deactivateCoupon(Integer couponId) throws WalletException;
}