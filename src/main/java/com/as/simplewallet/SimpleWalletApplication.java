package com.as.simplewallet;

import com.as.simplewallet.util.Constants;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

import java.util.TimeZone;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SimpleWalletApplication {

    public static void main(String[] args) {
        // set before Spring starts, so every date and time uses the Nepal time zone
        TimeZone.setDefault(TimeZone.getTimeZone(Constants.APP_TIME_ZONE));
        SpringApplication.run(SimpleWalletApplication.class, args);
    }
}