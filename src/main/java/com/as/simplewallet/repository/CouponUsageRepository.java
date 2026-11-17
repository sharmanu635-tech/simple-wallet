package com.as.simplewallet.repository;

import com.as.simplewallet.entity.CouponEntity;
import com.as.simplewallet.entity.CouponUsageEntity;
import com.as.simplewallet.entity.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CouponUsageRepository extends JpaRepository<CouponUsageEntity, Integer> {

    long countByCouponAndUser(CouponEntity coupon, UserEntity user);

    Page<CouponUsageEntity> findByUser(UserEntity user, Pageable pageable);
}