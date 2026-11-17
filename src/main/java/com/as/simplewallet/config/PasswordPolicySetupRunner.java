package com.as.simplewallet.config;

import com.as.simplewallet.entity.PasswordPolicyEntity;
import com.as.simplewallet.repository.PasswordPolicyRepository;
import com.as.simplewallet.util.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class PasswordPolicySetupRunner implements CommandLineRunner {

    private final PasswordPolicyRepository passwordPolicyRepository;

    @Override
    public void run(String... args) {
        if (passwordPolicyRepository.existsById(Constants.PASSWORD_POLICY_ID)) {
            return;
        }
        passwordPolicyRepository.save(PasswordPolicyEntity.builder()
                .id(Constants.PASSWORD_POLICY_ID)
                .minLength(8)
                .maxLength(64)
                .requireUppercase(true)
                .requireLowercase(true)
                .requireDigit(true)
                .requireSpecialCharacter(true)
                .allowWhitespace(false)
                .build());
        log.info("Default password policy created: 8 to 64 characters, all four character types.");
    }
}