package com.as.simplewallet.config;

import com.as.simplewallet.entity.TransactionLimitEntity;
import com.as.simplewallet.enums.TransactionTypeEnums;
import com.as.simplewallet.repository.TransactionLimitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
@Order(5)
@RequiredArgsConstructor
public class LimitSetupRunner implements CommandLineRunner {

    private final TransactionLimitRepository limitRepository;

    // minimum, maximum, daily and monthly limits
    @Override
    public void run(String... args) {
        seed(TransactionTypeEnums.LOAD, "10", "25000", "50000", "1000000");
        seed(TransactionTypeEnums.TRANSFER, "10", "25000", "50000", "500000");
        seed(TransactionTypeEnums.WITHDRAWAL, "100", "50000", "100000", "1000000");
    }

    private void seed(TransactionTypeEnums type, String min, String max, String daily, String monthly) {
        if (limitRepository.findByType(type).isPresent()) {
            return;
        }
        limitRepository.save(TransactionLimitEntity.builder()
                .type(type)
                .minAmount(new BigDecimal(min))
                .maxAmount(new BigDecimal(max))
                .dailyLimit(new BigDecimal(daily))
                .monthlyLimit(new BigDecimal(monthly))
                .build());
        log.info("Default {} limit created: min {}, max {}, daily {}, monthly {}",
                type, min, max, daily, monthly);
    }
}