package com.as.simplewallet.config;

import com.as.simplewallet.entity.RewardRuleEntity;
import com.as.simplewallet.repository.RewardRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Slf4j
@Component
@Order(6)
@RequiredArgsConstructor
public class RewardSetupRunner implements CommandLineRunner {

    private final RewardRuleRepository ruleRepository;

    // The admin can change all of them with the admin API.
    @Override
    public void run(String... args) {
        if (ruleRepository.count() == 0) {
            seed("100.00", "999.99", 1);
            seed("1000.00", "4999.99", 5);
            seed("5000.00", "25000.00", 10);
            log.info("Default reward ranges created: 100-999.99 = 1 point, 1000-4999.99 = 5, 5000-25000 = 10");
        }
    }

    private void seed(String min, String max, int points) {
        ruleRepository.save(RewardRuleEntity.builder()
                .minAmount(new BigDecimal(min))
                .maxAmount(new BigDecimal(max))
                .points(points)
                .active(true)
                .build());
    }
}