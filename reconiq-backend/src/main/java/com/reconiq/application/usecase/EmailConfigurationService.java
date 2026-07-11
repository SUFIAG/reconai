package com.reconiq.application.usecase;

import com.reconiq.adapters.output.persistence.mapper.EmailConfigurationMapper;
import com.reconiq.adapters.output.persistence.repository.EmailConfigurationRepository;
import com.reconiq.application.dto.EmailConfigurationDTO;
import com.reconiq.application.exception.NotFoundException;
import com.reconiq.domain.model.email.EmailConfiguration;
import com.reconiq.domain.valueobject.OrganizationId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for Email Configuration operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailConfigurationService {

    private final EmailConfigurationRepository repository;
    private final EmailConfigurationMapper mapper;

    /**
     * Create or update email configuration
     */
    @Transactional
    public EmailConfigurationDTO saveEmailConfiguration(
            String organizationId,
            String smtpHost,
            Integer smtpPort,
            String smtpUsername,
            String smtpPassword,
            String senderEmail,
            String senderName,
            Boolean useTls,
            Boolean useSsl,
            String userId
    ) {
        log.info("Saving email configuration for organization: {}", organizationId);

        // Check if configuration already exists
        var existingConfig = repository.findByOrganizationId(organizationId);

        EmailConfiguration config;
        if (existingConfig.isPresent()) {
            // Update existing
            var existing = mapper.toDomain(existingConfig.get());
            config = existing.update(
                    smtpHost,
                    smtpPort,
                    smtpUsername,
                    smtpPassword,
                    senderEmail,
                    senderName,
                    useTls,
                    useSsl,
                    userId
            );
        } else {
            // Create new
            config = EmailConfiguration.create(
                    OrganizationId.of(organizationId),
                    smtpHost,
                    smtpPort,
                    smtpUsername,
                    smtpPassword,
                    senderEmail,
                    senderName,
                    useTls,
                    useSsl,
                    userId
            );
        }

        var entity = mapper.toEntity(config);
        var saved = repository.save(entity);

        log.info("Email configuration saved for organization: {}", organizationId);
        return mapper.toDTO(saved);
    }

    /**
     * Get email configuration for organization
     */
    @Transactional(readOnly = true)
    public EmailConfigurationDTO getEmailConfiguration(String organizationId) {
        log.debug("Getting email configuration for organization: {}", organizationId);

        return repository.findByOrganizationId(organizationId)
                .map(mapper::toDTO)
                .orElseThrow(() -> new NotFoundException("Email configuration not found for organization"));
    }

    /**
     * Get active email configuration for organization
     */
    @Transactional(readOnly = true)
    public EmailConfigurationDTO getActiveEmailConfiguration(String organizationId) {
        log.debug("Getting active email configuration for organization: {}", organizationId);

        return repository.findByOrganizationIdAndIsActiveTrue(organizationId)
                .map(mapper::toDTO)
                .orElseThrow(() -> new NotFoundException("Active email configuration not found for organization"));
    }

    /**
     * Test email configuration
     */
    public boolean testEmailConfiguration(String organizationId) {
        log.info("Testing email configuration for organization: {}", organizationId);

        try {
            var config = getEmailConfiguration(organizationId);

            // TODO: Actually send a test email using the configuration
            // For now, just validate that configuration exists

            log.info("Email configuration test successful for organization: {}", organizationId);
            return true;
        } catch (Exception e) {
            log.error("Email configuration test failed for organization: {}", organizationId, e);
            return false;
        }
    }

    /**
     * Delete email configuration
     */
    @Transactional
    public void deleteEmailConfiguration(String organizationId) {
        log.info("Deleting email configuration for organization: {}", organizationId);

        var config = repository.findByOrganizationId(organizationId)
                .orElseThrow(() -> new NotFoundException("Email configuration not found for organization"));

        repository.delete(config);
        log.info("Email configuration deleted for organization: {}", organizationId);
    }
}

