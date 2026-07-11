package com.reconiq.adapters.output.persistence.mapper;

import com.reconiq.adapters.output.persistence.entity.UserEntity;
import com.reconiq.domain.model.user.User;
import com.reconiq.domain.valueobject.OrganizationId;
import com.reconiq.domain.valueobject.UserId;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * User persistence mapper
 */
@Mapper(componentModel = "spring")
public interface UserPersistenceMapper {

    default UserEntity toEntity(User domain) {
        if (domain == null) {
            return null;
        }

        return UserEntity.builder()
                .id(domain.getId().getValue())
                .organizationId(domain.getOrganizationId().getValue())
                .email(domain.getEmail())
                .passwordHash(domain.getPasswordHash())
                .firstName(domain.getFirstName())
                .lastName(domain.getLastName())
                .role(domain.getRole())
                .status(domain.getStatus())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .lastLoginAt(domain.getLastLoginAt())
                .failedLoginAttempts(domain.getFailedLoginAttempts())
                .lockedUntil(domain.getLockedUntil())
                .profilePictureUrl(domain.getProfilePictureUrl())
                .build();
    }

    default User toDomain(UserEntity entity) {
        if (entity == null) {
            return null;
        }

        return User.reconstitute(
                UserId.of(entity.getId()),
                OrganizationId.of(entity.getOrganizationId()),
                entity.getEmail(),
                entity.getPasswordHash(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getRole(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getLastLoginAt(),
                entity.getFailedLoginAttempts(),
                entity.getLockedUntil(),
                entity.getProfilePictureUrl()
        );
    }

    default void updateEntity(UserEntity entity, User domain) {
        if (entity == null || domain == null) {
            return;
        }

        entity.setEmail(domain.getEmail());
        entity.setPasswordHash(domain.getPasswordHash());
        entity.setFirstName(domain.getFirstName());
        entity.setLastName(domain.getLastName());
        entity.setRole(domain.getRole());
        entity.setStatus(domain.getStatus());
        entity.setUpdatedAt(domain.getUpdatedAt());
        entity.setLastLoginAt(domain.getLastLoginAt());
        entity.setFailedLoginAttempts(domain.getFailedLoginAttempts());
        entity.setLockedUntil(domain.getLockedUntil());
        entity.setProfilePictureUrl(domain.getProfilePictureUrl());
        entity.setTwoFactorEnabled(domain.getTwoFactorEnabled());
        entity.setTwoFactorSecret(domain.getTwoFactorSecret());
        entity.setTwoFactorBackupCodes(domain.getTwoFactorBackupCodes());
    }

    default List<User> toDomainList(List<UserEntity> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream()
                .map(this::toDomain)
                .toList();
    }
}

