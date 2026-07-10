package com.reconiq.adapters.output.persistence.mapper;

import com.reconiq.adapters.output.persistence.entity.OrganizationEntity;
import com.reconiq.domain.model.user.Organization;
import com.reconiq.domain.valueobject.OrganizationId;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * Organization persistence mapper
 */
@Mapper(componentModel = "spring")
public interface OrganizationPersistenceMapper {

    default OrganizationEntity toEntity(Organization domain) {
        if (domain == null) {
            return null;
        }

        return OrganizationEntity.builder()
                .id(domain.getId().getValue())
                .name(domain.getName())
                .code(domain.getCode())
                .industry(domain.getIndustry())
                .country(domain.getCountry())
                .timezone(domain.getTimezone())
                .contactEmail(domain.getContactEmail())
                .isActive(domain.getIsActive())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .maxUsers(domain.getMaxUsers())
                .currentUsers(domain.getCurrentUsers())
                .version(domain.getVersion())
                .build();
    }

    default Organization toDomain(OrganizationEntity entity) {
        if (entity == null) {
            return null;
        }

        return Organization.reconstitute(
                OrganizationId.of(entity.getId()),
                entity.getName(),
                entity.getCode(),
                entity.getIndustry(),
                entity.getCountry(),
                entity.getTimezone(),
                entity.getContactEmail(),
                entity.getIsActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getMaxUsers(),
                entity.getCurrentUsers(),
                entity.getVersion()
        );
    }

    default List<Organization> toDomainList(List<OrganizationEntity> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream()
                .map(this::toDomain)
                .toList();
    }
}

