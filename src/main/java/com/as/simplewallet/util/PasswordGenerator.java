package com.as.simplewallet.util;

import com.as.simplewallet.entity.PasswordPolicyEntity;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.repository.PasswordPolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Makes the temporary password. It follows current password policy.
@Component
@RequiredArgsConstructor
public class PasswordGenerator {

    private static final String UPPER = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijkmnopqrstuvwxyz";
    private static final String DIGITS = "23456789";
    private static final String SPECIAL = "@#$%&*!?";
    private static final String ALL = UPPER + LOWER + DIGITS + SPECIAL;

    private static final int PREFERRED_LENGTH = 12;
    private static final int BCRYPT_MAX_LENGTH = 72;

    private final PasswordPolicyRepository passwordPolicyRepository;
    private final SecureRandom random = new SecureRandom();

    public String generate() throws WalletException {
        PasswordPolicyEntity policy = passwordPolicyRepository.findById(Constants.PASSWORD_POLICY_ID)
                .orElseThrow(GenericExceptions::passwordPolicyNotFound);

        int length = Math.max(policy.getMinLength(), PREFERRED_LENGTH);
        length = Math.min(length, Math.min(policy.getMaxLength(), BCRYPT_MAX_LENGTH));

        List<Character> characters = new ArrayList<>();

        // one character of every type the policy asks for
        if (policy.isRequireUppercase()) {
            characters.add(pick(UPPER));
        }
        if (policy.isRequireLowercase()) {
            characters.add(pick(LOWER));
        }
        if (policy.isRequireDigit()) {
            characters.add(pick(DIGITS));
        }
        if (policy.isRequireSpecialCharacter()) {
            characters.add(pick(SPECIAL));
        }

        // the rest is random
        while (characters.size() < length) {
            characters.add(pick(ALL));
        }

        // all the required characters not always in start so
        Collections.shuffle(characters, random);

        StringBuilder password = new StringBuilder();
        for (char c : characters) {
            password.append(c);
        }
        return password.toString();
    }

    private char pick(String source) {
        return source.charAt(random.nextInt(source.length()));
    }
}