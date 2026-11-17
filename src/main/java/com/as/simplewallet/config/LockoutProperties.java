package com.as.simplewallet.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.lockout")
public class LockoutProperties {

    private int maxLoginAttempts = 5;
    private int loginLockMinutes = 15;
    private int maxPinAttempts = 5;
    private int pinLockMinutes = 15;
}