package com.as.simplewallet.config;

import com.as.simplewallet.entity.FeeSettingEntity;
import com.as.simplewallet.enums.FeeTypeEnums;
import com.as.simplewallet.enums.TransactionTypeEnums;
import com.as.simplewallet.repository.FeeSettingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
@Order(4)
@RequiredArgsConstructor
public class FeeSetupRunner implements CommandLineRunner {

    private final FeeSettingRepository feeSettingRepository;

    @Override
    public void run(String... args) {
        seed(TransactionTypeEnums.TRANSFER, FeeTypeEnums.FIXED, "5.00");
        seed(TransactionTypeEnums.WITHDRAWAL, FeeTypeEnums.FIXED, "10.00");
    }

    private void seed(TransactionTypeEnums type, FeeTypeEnums feeType, String value) {
        if (feeSettingRepository.findByType(type).isPresent()) {
            return;
        }
        feeSettingRepository.save(FeeSettingEntity.builder()
                .type(type)
                .feeType(feeType)
                .feeValue(new BigDecimal(value))
                .active(true)
                .build());
        log.info("Default {} fee created: {} {}", type, feeType, value);
    }
}