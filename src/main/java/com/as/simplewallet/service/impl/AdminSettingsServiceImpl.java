package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.FeeSettingEntity;
import com.as.simplewallet.entity.TransactionLimitEntity;
import com.as.simplewallet.enums.FeeTypeEnums;
import com.as.simplewallet.enums.TransactionTypeEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.mapper.AdminMapper;
import com.as.simplewallet.payload.request.FeeSettingRequestDTO;
import com.as.simplewallet.payload.response.FeeSettingResponseDTO;
import com.as.simplewallet.payload.request.LimitRequestDTO;
import com.as.simplewallet.payload.response.LimitResponseDTO;
import com.as.simplewallet.repository.FeeSettingRepository;
import com.as.simplewallet.repository.TransactionLimitRepository;
import com.as.simplewallet.service.AdminSettingsService;
import com.as.simplewallet.util.GenericExceptions;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminSettingsServiceImpl implements AdminSettingsService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final FeeSettingRepository feeSettingRepository;
    private final TransactionLimitRepository limitRepository;
    private final AdminMapper adminMapper;

    // ---------- fees ----------

    @Override
    @Transactional(readOnly = true)
    public List<FeeSettingResponseDTO> getFees() {
        return adminMapper.toFeeResponseList(feeSettingRepository.findAll(Sort.by("feeId")));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FeeSettingResponseDTO updateFee(TransactionTypeEnums type, FeeSettingRequestDTO requestDTO)
            throws WalletException {
        FeeSettingEntity fee = feeSettingRepository.findByType(type)
                .orElseThrow(() -> GenericExceptions.feeNotFound(type));

        // a percentage is at most 100
        BigDecimal value = requestDTO.getFeeValue();
        if (requestDTO.getFeeType() == FeeTypeEnums.PERCENTAGE && value.compareTo(HUNDRED) > 0) {
            throw GenericExceptions.invalidFeeSetup();
        }

        fee.setFeeType(requestDTO.getFeeType());
        fee.setFeeValue(value.setScale(2, RoundingMode.HALF_UP));
        fee.setActive(requestDTO.getActive());

        return adminMapper.toFeeResponse(feeSettingRepository.save(fee));
    }

    // ---------- limits ----------

    @Override
    @Transactional(readOnly = true)
    public List<LimitResponseDTO> getLimits() {
        return adminMapper.toLimitResponseList(limitRepository.findAll(Sort.by("limitId")));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LimitResponseDTO updateLimit(TransactionTypeEnums type, LimitRequestDTO requestDTO)
            throws WalletException {
        TransactionLimitEntity limit = limitRepository.findByType(type)
                .orElseThrow(() -> GenericExceptions.limitNotFound(type));

        BigDecimal min = requestDTO.getMinAmount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal max = requestDTO.getMaxAmount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal daily = requestDTO.getDailyLimit().setScale(2, RoundingMode.HALF_UP);
        BigDecimal monthly = requestDTO.getMonthlyLimit().setScale(2, RoundingMode.HALF_UP);

        // the numbers must make sense together: min <= max <= daily <= monthly
        if (min.compareTo(max) > 0) {
            throw GenericExceptions.minimumAboveMaximum();
        }
        if (daily.compareTo(max) < 0) {
            throw GenericExceptions.dailyLimitBelowMaximum();
        }
        if (monthly.compareTo(daily) < 0) {
            throw GenericExceptions.monthlyLimitBelowDaily();
        }

        limit.setMinAmount(min);
        limit.setMaxAmount(max);
        limit.setDailyLimit(daily);
        limit.setMonthlyLimit(monthly);

        return adminMapper.toLimitResponse(limitRepository.save(limit));
    }
}