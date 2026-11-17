package com.as.simplewallet.entity;

import com.as.simplewallet.enums.CouponRewardTypeEnums;
import com.as.simplewallet.enums.CouponValueTypeEnums;
import com.as.simplewallet.enums.TransactionTypeEnums;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "coupons")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CouponEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer couponId;

    @Column(unique = true, nullable = false, length = 50)
    private String code;

    @Column(length = 255)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CouponRewardTypeEnums rewardType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CouponValueTypeEnums valueType;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal rewardValue;

    // the most a PERCENTAGE coupon can give (money for cashback, points for points)
    @Column(precision = 19, scale = 2)
    private BigDecimal capAmount;

    // the least payment the coupon needs
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal minAmount;

    @Column(nullable = false)
    private LocalDate startDate;

    // the coupon works up to and including this day
    @Column(nullable = false)
    private LocalDate expiryDate;

    @Column(nullable = false)
    private Integer totalUsageLimit;

    @Column(nullable = false)
    private Integer perUserLimit;

    @Column(nullable = false)
    @Builder.Default
    private Integer usedCount = 0;

    // the payment type the coupon needs
    @Enumerated(EnumType.STRING)
    private TransactionTypeEnums applicableType;

    // true when the coupon can be claimed without any payment
    private boolean standalone;

    // soft delete: a deactivated coupon is only switched off
    private boolean active;

    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}