package com.as.simplewallet.service;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.AvailableCouponResponseDTO;
import com.as.simplewallet.payload.request.ClaimCouponRequestDTO;
import com.as.simplewallet.payload.response.CouponClaimResponseDTO;
import com.as.simplewallet.payload.response.CouponUsageResponseDTO;
import com.as.simplewallet.payload.response.PageResponseDTO;

import java.util.List;

public interface UserCouponService {

    // claims a standalone coupon, such as a welcome bonus, that needs no payment
    CouponClaimResponseDTO claim(String mobileNumber, ClaimCouponRequestDTO requestDTO)
            throws WalletException;

    // the coupons that are active today and not used up
    List<AvailableCouponResponseDTO> getAvailableCoupons();

    PageResponseDTO<CouponUsageResponseDTO> getHistory(
            String mobileNumber, int page, int size, String sortBy, String sortDir) throws WalletException;
}