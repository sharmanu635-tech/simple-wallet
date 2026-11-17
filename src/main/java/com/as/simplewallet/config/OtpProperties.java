package com.as.simplewallet.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.otp")
public class OtpProperties {

    private int length = 6;
    private int expiryMinutes = 5;
    private int maxAttempts = 3;
    private int resendCooldownSeconds = 60;
    private int maxResendsPerHour = 3;
    private boolean logInConsole = false;
}