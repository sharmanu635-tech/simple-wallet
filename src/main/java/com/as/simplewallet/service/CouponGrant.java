package com.as.simplewallet.service;

import com.as.simplewallet.entity.CouponEntity;

import java.math.BigDecimal;

// What a coupon gives for one use. It is made after every coupon rule has passed.
public record CouponGrant(CouponEntity coupon, BigDecimal cashbackAmount, int points) {
}