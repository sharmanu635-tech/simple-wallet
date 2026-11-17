package com.as.simplewallet.util;

import com.as.simplewallet.config.OtpProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
@RequiredArgsConstructor
public class OtpUtil {

    private final OtpProperties otpProperties;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom random = new SecureRandom();

    public String generate() {
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < otpProperties.getLength(); i++) {
            otp.append(random.nextInt(10));
        }
        return otp.toString();
    }

    public String hash(String otp) {
        return passwordEncoder.encode(otp);
    }

    public boolean matches(String otp, String otpHash) {
        return passwordEncoder.matches(otp, otpHash);
    }
}