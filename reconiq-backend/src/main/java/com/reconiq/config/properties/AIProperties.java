package com.reconiq.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "reconiq.ai")
public class AIProperties {
    private String provider;
    private String apiKey;
    private String model;
    private Integer timeoutSeconds;
}