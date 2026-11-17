package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.FeeSettingEntity;
import com.as.simplewallet.enums.FeeTypeEnums;
import com.as.simplewallet.enums.TransactionTypeEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.repository.FeeSettingRepository;
import com.as.simplewallet.service.FeeService;
import com.as.simplewallet.util.GenericExceptions;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class FeeServiceImpl implements FeeService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final FeeSettingRepository feeSettingRepository;

    @Override
    public BigDecimal calculate(TransactionTypeEnums type, BigDecimal amount) throws WalletException {
        FeeSettingEntity setting = feeSettingRepository.findByType(type)
                .orElseThrow(() -> GenericExceptions.feeNotFound(type));

        // a switched-off fee is 0
        if (!setting.isActive()) {
            return BigDecimal.ZERO.setScale(2);
        }

        BigDecimal value = setting.getFeeValue();
        if (value == null || value.signum() < 0) {
            throw GenericExceptions.invalidFeeSetup();
        }

        if (setting.getFeeType() == FeeTypeEnums.PERCENTAGE) {
            if (value.compareTo(HUNDRED) > 0) {
                throw GenericExceptions.invalidFeeSetup();
            }
            // for example 1.5 percent of 1000 is 15.00
            return amount.multiply(value).divide(HUNDRED, 2, RoundingMode.HALF_UP);
        }

        return value.setScale(2, RoundingMode.HALF_UP);
    }
}