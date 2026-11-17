package com.as.simplewallet.config;

import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.enums.AdminRoleEnums;
import com.as.simplewallet.enums.UserRoleEnums;
import com.as.simplewallet.enums.UserStatusEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.repository.UserRepository;
import com.as.simplewallet.util.MaskUtil;
import com.as.simplewallet.util.PasswordPolicyValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@Order(3)
@RequiredArgsConstructor
public class InitialSetupRunner implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordPolicyValidator passwordPolicyValidator;
    private final LockoutProperties lockoutProperties;

    @Value("${app.initial-admin.mobile-number}")
    private String mobileNumber;

    @Value("${app.initial-admin.email}")
    private String email;

    @Value("${app.initial-admin.password}")
    private String password;

    @Value("${app.initial-admin.first-name}")
    private String firstName;

    @Value("${app.initial-admin.last-name}")
    private String lastName;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.existsByRole(UserRoleEnums.ADMIN)) {
            log.info("An admin already exists. Initial setup skipped.");
            return;
        }

        if (mobileNumber == null || !mobileNumber.matches("\\d{10}")) {
            throw new IllegalStateException("INITIAL_ADMIN_MOBILE must be exactly 10 digits.");
        }

        String adminEmail = email.trim().toLowerCase();
        if (userRepository.existsByMobileNumber(mobileNumber)
                || userRepository.existsByEmailIgnoreCase(adminEmail)) {
            log.warn("The initial admin mobile number or email is already used by another user. "
                    + "Admin was not created.");
            return;
        }

        // the password of the first super admin follows the policy like every other password
        try {
            passwordPolicyValidator.enforce(password);
        } catch (WalletException e) {
            throw new IllegalStateException(
                    "INITIAL_ADMIN_PASSWORD does not follow the password policy: " + e.getMessage(), e);
        }

        userRepository.save(UserEntity.builder()
                .mobileNumber(mobileNumber)
                .email(adminEmail)
                .firstName(firstName)
                .lastName(lastName)
                .password(passwordEncoder.encode(password))
                .role(UserRoleEnums.ADMIN)
                .adminRole(AdminRoleEnums.SUPER_ADMIN)
                .status(UserStatusEnums.ACTIVE)
                .passwordChangeRequired(false)
                .remainingLoginAttempts(lockoutProperties.getMaxLoginAttempts())
                .build());

        log.info("Initial SUPER_ADMIN created with mobile number {}.", MaskUtil.mobile(mobileNumber));
    }
}