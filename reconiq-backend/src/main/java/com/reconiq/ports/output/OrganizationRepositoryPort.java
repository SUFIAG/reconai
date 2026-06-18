package com.reconiq.ports.output;

import com.reconiq.domain.model.user.Organization;
import com.reconiq.domain.valueobject.OrganizationId;

import java.util.List;
import java.util.Optional;

/**
 * Organization repository port
 */
public interface OrganizationRepositoryPort {

    /**
     * Save or update organization
     */
    Organization save(Organization organization);

    /**
     * Find organization by ID
     */
    Optional<Organization> findById(OrganizationId id);

    /**
     * Find organization by code
     */
    Optional<Organization> findByCode(String code);

    /**
     * Find all active organizations
     */
    List<Organization> findAllActive();

    /**
     * Check if code exists
     */
    boolean existsByCode(String code);

    /**
     * Delete organization
     */
    void deleteById(OrganizationId id);
}

