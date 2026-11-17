package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.CouponUsageEntity;
import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.mapper.CouponMapper;
import com.as.simplewallet.payload.response.AvailableCouponResponseDTO;
import com.as.simplewallet.payload.request.ClaimCouponRequestDTO;
import com.as.simplewallet.payload.response.CouponClaimResponseDTO;
import com.as.simplewallet.payload.response.CouponUsageResponseDTO;
import com.as.simplewallet.payload.response.PageResponseDTO;
import com.as.simplewallet.repository.CouponRepository;
import com.as.simplewallet.repository.CouponUsageRepository;
import com.as.simplewallet.repository.UserRepository;
import com.as.simplewallet.service.UserCouponService;
import com.as.simplewallet.util.GenericExceptions;
import com.as.simplewallet.util.MaskUtil;
import com.as.simplewallet.util.PageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserCouponServiceImpl implements UserCouponService {

    private static final Map<String, String> SORTABLE_FIELDS = Map.of(
            "createdAt", "createdAt"
    );

    private final UserRepository userRepository;
    private final CouponRepository couponRepository;
    private final CouponUsageRepository usageRepository;
    private final MoneyProcessor moneyProcessor;
    private final CouponMapper couponMapper;

    // The wallet is locked inside MoneyProcessor, so a double tap cannot claim twice.
    @Override
    public CouponClaimResponseDTO claim(String mobileNumber, ClaimCouponRequestDTO requestDTO)
            throws WalletException {
        String code = requestDTO.getCode().trim().toUpperCase();
        return moneyProcessor.claimCoupon(mobileNumber, code);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AvailableCouponResponseDTO> getAvailableCoupons() {
        return couponMapper.toAvailableResponseList(couponRepository.findAvailable(LocalDate.now()));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<CouponUsageResponseDTO> getHistory(
            String mobileNumber, int page, int size, String sortBy, String sortDir) throws WalletException {
        Pageable pageable = PageUtil.pageable(page, size, sortBy, sortDir, SORTABLE_FIELDS, "usageId");

        UserEntity user = userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> GenericExceptions.userNotFound(MaskUtil.mobile(mobileNumber)));

        Page<CouponUsageEntity> result = usageRepository.findByUser(user, pageable);

        return PageUtil.toResponse(result, couponMapper.toUsageResponseList(result.getContent()), sortBy);
    }
}