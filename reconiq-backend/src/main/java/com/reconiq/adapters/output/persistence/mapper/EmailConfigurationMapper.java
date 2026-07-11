package com.reconiq.adapters.output.persistence.mapper;

import com.reconiq.adapters.output.persistence.entity.EmailConfigurationEntity;
import com.reconiq.application.dto.EmailConfigurationDTO;
import com.reconiq.domain.model.email.EmailConfiguration;
import com.reconiq.domain.valueobject.OrganizationId;
import org.mapstruct.Mapper;

/**
 * Email Configuration persistence mapper
 */
@Mapper(componentModel = "spring")
public interface EmailConfigurationMapper {

    default EmailConfigurationEntity toEntity(EmailConfiguration domain) {
        if (domain == null) {
            return null;
        }

        return EmailConfigurationEntity.builder()
                .id(domain.getId())
                .organizationId(domain.getOrganizationId().getValue())
                .smtpHost(domain.getSmtpHost())
                .smtpPort(domain.getSmtpPort())
                .smtpUsername(domain.getSmtpUsername())
                .smtpPassword(domain.getSmtpPassword())
                .senderEmail(domain.getSenderEmail())
                .senderName(domain.getSenderName())
                .useTls(domain.getUseTls())
                .useSsl(domain.getUseSsl())
                .isActive(domain.getIsActive())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .createdBy(domain.getCreatedBy())
                .updatedBy(domain.getUpdatedBy())
                .build();
    }

    default EmailConfiguration toDomain(EmailConfigurationEntity entity) {
        if (entity == null) {
            return null;
        }

        return EmailConfiguration.reconstitute(
                entity.getId(),
                OrganizationId.of(entity.getOrganizationId()),
                entity.getSmtpHost(),
                entity.getSmtpPort(),
                entity.getSmtpUsername(),
                entity.getSmtpPassword(),
                entity.getSenderEmail(),
                entity.getSenderName(),
                entity.getUseTls(),
                entity.getUseSsl(),
                entity.getIsActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getCreatedBy(),
                entity.getUpdatedBy()
        );
    }

    default EmailConfigurationDTO toDTO(EmailConfiguration domain) {
        if (domain == null) {
            return null;
        }

        return EmailConfigurationDTO.builder()
                .id(domain.getId())
                .organizationId(domain.getOrganizationId().getValue())
                .smtpHost(domain.getSmtpHost())
                .smtpPort(domain.getSmtpPort())
                .smtpUsername(domain.getSmtpUsername())
                .senderEmail(domain.getSenderEmail())
                .senderName(domain.getSenderName())
                .useTls(domain.getUseTls())
                .useSsl(domain.getUseSsl())
                .isActive(domain.getIsActive())
                .build();
    }

    default EmailConfigurationDTO toDTO(EmailConfigurationEntity entity) {
        if (entity == null) {
            return null;
        }

        return EmailConfigurationDTO.builder()
                .id(entity.getId())
                .organizationId(entity.getOrganizationId())
                .smtpHost(entity.getSmtpHost())
                .smtpPort(entity.getSmtpPort())
                .smtpUsername(entity.getSmtpUsername())
                .senderEmail(entity.getSenderEmail())
                .senderName(entity.getSenderName())
                .useTls(entity.getUseTls())
                .useSsl(entity.getUseSsl())
                .isActive(entity.getIsActive())
                .build();
    }
}

