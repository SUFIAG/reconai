package com.reconiq.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "reconiq.security.jwt")
public class JwtProperties {
    private String secret;
    private Long expirationMs;
}