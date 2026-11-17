package com.as.simplewallet.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.token")
public class TokenProperties {

    private int expiryMinutes = 15;
    private int firstLoginExpiryHours = 24;
}