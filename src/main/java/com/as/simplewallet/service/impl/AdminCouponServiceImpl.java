package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.CouponEntity;
import com.as.simplewallet.enums.CouponRewardTypeEnums;
import com.as.simplewallet.enums.CouponValueTypeEnums;
import com.as.simplewallet.enums.TransactionTypeEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.mapper.CouponMapper;
import com.as.simplewallet.payload.request.CouponRequestDTO;
import com.as.simplewallet.payload.response.CouponResponseDTO;
import com.as.simplewallet.payload.response.PageResponseDTO;
import com.as.simplewallet.repository.CouponRepository;
import com.as.simplewallet.service.AdminCouponService;
import com.as.simplewallet.util.GenericExceptions;
import com.as.simplewallet.util.PageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminCouponServiceImpl implements AdminCouponService {

    private static final Map<String, String> SORTABLE_FIELDS = Map.of(
            "createdAt", "createdAt",
            "code", "code",
            "expiryDate", "expiryDate",
            "usedCount", "usedCount"
    );

    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal MAX_POINTS = new BigDecimal("1000000");

    private final CouponRepository couponRepository;
    private final CouponMapper couponMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CouponResponseDTO createCoupon(CouponRequestDTO requestDTO) throws WalletException {
        String code = requestDTO.getCode().trim().toUpperCase();

        validateSetup(requestDTO);

        if (couponRepository.existsByCode(code)) {
            throw GenericExceptions.couponCodeExists(code);
        }

        CouponEntity coupon = CouponEntity.builder()
                .code(code)
                .usedCount(0)
                .build();
        applyFields(coupon, requestDTO);

        return couponMapper.toResponse(couponRepository.save(coupon));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<CouponResponseDTO> getCoupons(
            int page, int size, String sortBy, String sortDir, Boolean active) throws WalletException {
        Pageable pageable = PageUtil.pageable(page, size, sortBy, sortDir, SORTABLE_FIELDS, "couponId");

        Page<CouponEntity> result = active == null
                ? couponRepository.findAll(pageable)
                : couponRepository.findByActive(active, pageable);

        return PageUtil.toResponse(result, couponMapper.toResponseList(result.getContent()), sortBy);
    }

    @Override
    @Transactional(readOnly = true)
    public CouponResponseDTO getCoupon(Integer couponId) throws WalletException {
        CouponEntity coupon = couponRepository.findById(couponId)
                .orElseThrow(() -> GenericExceptions.couponNotFound(couponId));
        return couponMapper.toResponse(coupon);
    }

    // The coupon row is locked, so the change cannot overwrite a use that happens at the
    // same moment. The code and the used count are never changed here.
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CouponResponseDTO updateCoupon(Integer couponId, CouponRequestDTO requestDTO)
            throws WalletException {
        validateSetup(requestDTO);

        CouponEntity coupon = couponRepository.findWithLockByCouponId(couponId)
                .orElseThrow(() -> GenericExceptions.couponNotFound(couponId));

        applyFields(coupon, requestDTO);
        return couponMapper.toResponse(couponRepository.save(coupon));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deactivateCoupon(Integer couponId) throws WalletException {
        CouponEntity coupon = couponRepository.findWithLockByCouponId(couponId)
                .orElseThrow(() -> GenericExceptions.couponNotFound(couponId));

        coupon.setActive(false);
        couponRepository.save(coupon);
    }

    // ---------- helpers ----------

    private void applyFields(CouponEntity coupon, CouponRequestDTO dto) {
        coupon.setDescription(dto.getDescription() == null || dto.getDescription().isBlank()
                ? null : dto.getDescription().trim());
        coupon.setRewardType(dto.getRewardType());
        coupon.setValueType(dto.getValueType());
        coupon.setRewardValue(dto.getRewardValue().setScale(2, RoundingMode.HALF_UP));
        coupon.setCapAmount(dto.getCapAmount() == null
                ? null : dto.getCapAmount().setScale(2, RoundingMode.HALF_UP));
        coupon.setMinAmount(dto.getMinAmount().setScale(2, RoundingMode.HALF_UP));
        coupon.setStartDate(dto.getStartDate());
        coupon.setExpiryDate(dto.getExpiryDate());
        coupon.setTotalUsageLimit(dto.getTotalUsageLimit());
        coupon.setPerUserLimit(dto.getPerUserLimit());
        coupon.setApplicableType(dto.getStandalone() ? null : dto.getApplicableType());
        coupon.setStandalone(dto.getStandalone());
        coupon.setActive(dto.getActive());
    }

    // CPN009: check the percentage, the cap and the dates (and the rules that go with them)
    private void validateSetup(CouponRequestDTO dto) throws WalletException {
        BigDecimal value = dto.getRewardValue();
        boolean percentage = dto.getValueType() == CouponValueTypeEnums.PERCENTAGE;
        boolean points = dto.getRewardType() == CouponRewardTypeEnums.POINTS;

        if (value.signum() <= 0) {
            throw GenericExceptions.invalidCouponSetup();
        }
        if (percentage && value.compareTo(HUNDRED) > 0) {
            throw GenericExceptions.invalidCouponSetup();
        }

        // points are whole numbers
        if (points && !percentage && (isFraction(value) || value.compareTo(MAX_POINTS) > 0)) {
            throw GenericExceptions.invalidCouponSetup();
        }

        // a cap is only for a percentage coupon
        BigDecimal cap = dto.getCapAmount();
        if (cap != null) {
            if (!percentage || cap.signum() <= 0) {
                throw GenericExceptions.invalidCouponSetup();
            }
            if (points && (isFraction(cap) || cap.compareTo(MAX_POINTS) > 0)) {
                throw GenericExceptions.invalidCouponSetup();
            }
        }

        if (dto.getExpiryDate().isBefore(dto.getStartDate())) {
            throw GenericExceptions.invalidCouponSetup();
        }

        if (Boolean.TRUE.equals(dto.getStandalone())) {
            // nothing to take a percentage of, and no payment type
            if (percentage || dto.getApplicableType() != null) {
                throw GenericExceptions.invalidCouponSetup();
            }
        } else if (dto.getApplicableType() != TransactionTypeEnums.LOAD) {
            // a coupon is used with a load, so LOAD is the only payment type it can need
            throw GenericExceptions.invalidCouponSetup();
        }
    }

    private boolean isFraction(BigDecimal value) {
        return value.stripTrailingZeros().scale() > 0;
    }
}