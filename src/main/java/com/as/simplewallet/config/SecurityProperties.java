package com.as.simplewallet.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.security")
public class SecurityProperties {

    private List<PublicEndpoint> publicEndpoints = new ArrayList<>();

    private Cors cors = new Cors();

    @Getter
    @Setter
    public static class PublicEndpoint {
        private List<String> methods = new ArrayList<>();
        private List<String> paths = new ArrayList<>();
    }

    @Getter
    @Setter
    public static class Cors {
        private List<String> allowedOrigins = new ArrayList<>();
        private List<String> allowedMethods = List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS");
        private List<String> allowedHeaders = List.of("*");
        private boolean allowCredentials = false;
    }
}