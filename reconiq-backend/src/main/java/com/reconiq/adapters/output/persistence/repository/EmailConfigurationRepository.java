package com.reconiq.adapters.output.persistence.repository;

import com.reconiq.adapters.output.persistence.entity.EmailConfigurationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Email Configuration
 */
@Repository
public interface EmailConfigurationRepository extends JpaRepository<EmailConfigurationEntity, String> {

    Optional<EmailConfigurationEntity> findByOrganizationId(String organizationId);

    Optional<EmailConfigurationEntity> findByOrganizationIdAndIsActiveTrue(String organizationId);
}

