package com.reconiq.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * PHASE 7: Swagger/OpenAPI Configuration
 * API documentation configuration
 */
@Configuration
public class SwaggerConfig {

    @Value("${spring.application.name:reconiq-backend}")
    private String applicationName;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("ReconIQ API")
                        .version("1.0.0")
                        .description("AI-Powered Financial Reconciliation Platform - RESTful API Documentation")
                        .contact(new Contact()
                                .name("ReconIQ Team")
                                .email("support@reconiq.com"))
                        .license(new License()
                                .name("Proprietary")
                                .url("https://reconiq.com/license")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local Development"),
                        new Server()
                                .url("https://api.reconiq.com")
                                .description("Production")
                ));
    }
}