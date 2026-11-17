package com.as.simplewallet.util;

import com.as.simplewallet.entity.PasswordPolicyEntity;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.repository.PasswordPolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class PasswordPolicyValidator {

    private static final int MAX_PASSWORD_BYTES = 72;

    private final PasswordPolicyRepository passwordPolicyRepository;

    public void enforce(String password) throws WalletException {
        if (password != null && password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw GenericExceptions.passwordTooLong(MAX_PASSWORD_BYTES);
        }

        PasswordPolicyEntity policy = passwordPolicyRepository.findById(Constants.PASSWORD_POLICY_ID)
                .orElseThrow(GenericExceptions::passwordPolicyNotFound);

        if (password == null || password.length() < policy.getMinLength()) {
            throw GenericExceptions.passwordTooShort(policy.getMinLength());
        }

        if (password.length() > policy.getMaxLength()) {
            throw GenericExceptions.passwordTooLong(policy.getMaxLength());
        }

        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (char c : password.toCharArray()) {
            if (Character.isWhitespace(c)) {
                if (!policy.isAllowWhitespace()) {
                    throw GenericExceptions.passwordContainsWhitespace();
                }
                continue;
            }
            if (Character.isUpperCase(c)) {
                hasUpper = true;
            } else if (Character.isLowerCase(c)) {
                hasLower = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else if (!Character.isLetterOrDigit(c)) {
                hasSpecial = true;
            }
        }

        if (policy.isRequireUppercase() && !hasUpper) {
            throw GenericExceptions.passwordMissingUppercase();
        }
        if (policy.isRequireLowercase() && !hasLower) {
            throw GenericExceptions.passwordMissingLowercase();
        }
        if (policy.isRequireDigit() && !hasDigit) {
            throw GenericExceptions.passwordMissingDigit();
        }
        if (policy.isRequireSpecialCharacter() && !hasSpecial) {
            throw GenericExceptions.passwordMissingSpecialCharacter();
        }
    }
}