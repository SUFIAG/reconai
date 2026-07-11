package com.reconiq.adapters.input.rest.controller;

import com.reconiq.application.dto.EmailConfigurationDTO;
import com.reconiq.application.usecase.EmailConfigurationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for Email Configuration operations
 */
@RestController
@RequestMapping("/api/v1/email-config")
@RequiredArgsConstructor
@Slf4j
public class EmailConfigurationController {

    private final EmailConfigurationService emailConfigService;

    /**
     * Save or update email configuration
     */
    @PostMapping
    public ResponseEntity<EmailConfigurationDTO> saveConfiguration(
            @RequestBody EmailConfigRequest request,
            Authentication authentication
    ) {
        var userId = authentication.getName();
        var organizationId = (String) ((Map<String, Object>) authentication.getDetails())
                .getOrDefault("organizationId", "");

        log.info("Saving email configuration for organization: {}", organizationId);

        var config = emailConfigService.saveEmailConfiguration(
                organizationId,
                request.smtpHost(),
                request.smtpPort(),
                request.smtpUsername(),
                request.smtpPassword(),
                request.senderEmail(),
                request.senderName(),
                request.useTls(),
                request.useSsl(),
                userId
        );

        return ResponseEntity.ok(config);
    }

    /**
     * Get email configuration
     */
    @GetMapping
    public ResponseEntity<EmailConfigurationDTO> getConfiguration(Authentication authentication) {
        var organizationId = (String) ((Map<String, Object>) authentication.getDetails())
                .getOrDefault("organizationId", "");

        log.debug("Getting email configuration for organization: {}", organizationId);

        var config = emailConfigService.getEmailConfiguration(organizationId);
        return ResponseEntity.ok(config);
    }

    /**
     * Test email configuration
     */
    @PostMapping("/test")
    public ResponseEntity<Map<String, Object>> testConfiguration(Authentication authentication) {
        var organizationId = (String) ((Map<String, Object>) authentication.getDetails())
                .getOrDefault("organizationId", "");

        log.info("Testing email configuration for organization: {}", organizationId);

        boolean success = emailConfigService.testEmailConfiguration(organizationId);

        return ResponseEntity.ok(Map.of(
                "success", success,
                "message", success ? "Email configuration is valid" : "Email configuration test failed"
        ));
    }

    /**
     * Delete email configuration
     */
    @DeleteMapping
    public ResponseEntity<Map<String, String>> deleteConfiguration(Authentication authentication) {
        var organizationId = (String) ((Map<String, Object>) authentication.getDetails())
                .getOrDefault("organizationId", "");

        log.info("Deleting email configuration for organization: {}", organizationId);

        emailConfigService.deleteEmailConfiguration(organizationId);

        return ResponseEntity.ok(Map.of(
                "message", "Email configuration deleted successfully"
        ));
    }

    /**
     * Email configuration request DTO
     */
    public record EmailConfigRequest(
            String smtpHost,
            Integer smtpPort,
            String smtpUsername,
            String smtpPassword,
            String senderEmail,
            String senderName,
            Boolean useTls,
            Boolean useSsl
    ) {}
}

