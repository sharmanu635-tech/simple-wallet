package com.as.simplewallet.service;

import com.as.simplewallet.entity.CouponEntity;

import java.math.BigDecimal;

public record CouponGrant(CouponEntity coupon, BigDecimal cashbackAmount, int points) {
}