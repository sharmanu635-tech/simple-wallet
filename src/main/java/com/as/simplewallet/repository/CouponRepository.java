package com.as.simplewallet.repository;

import com.as.simplewallet.entity.CouponEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CouponRepository extends JpaRepository<CouponEntity, Integer> {

    boolean existsByCode(String code);

    Page<CouponEntity> findByActive(boolean active, Pageable pageable);

    // Locks the coupon row until the transaction ends
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CouponEntity> findWithLockByCode(String code);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CouponEntity> findWithLockByCouponId(Integer couponId);

    @Query("select c from CouponEntity c where c.active = true "
            + "and c.startDate <= :today and c.expiryDate >= :today "
            + "and c.usedCount < c.totalUsageLimit order by c.expiryDate asc")
    List<CouponEntity> findAvailable(@Param("today") LocalDate today);
}