package com.reconiq.ports.output;

import com.reconiq.domain.model.user.User;
import com.reconiq.domain.valueobject.OrganizationId;
import com.reconiq.domain.valueobject.UserId;

import java.util.List;
import java.util.Optional;

/**
 * User repository port
 */
public interface UserRepositoryPort {

    /**
     * Save or update user
     */
    User save(User user);

    /**
     * Find user by ID
     */
    Optional<User> findById(UserId id);

    /**
     * Find user by email
     */
    Optional<User> findByEmail(String email);

    /**
     * Find all users in organization
     */
    List<User> findByOrganizationId(OrganizationId organizationId);

    /**
     * Check if email exists
     */
    boolean existsByEmail(String email);

    /**
     * Delete user
     */
    void deleteById(UserId id);

    /**
     * Count users in organization
     */
    long countByOrganizationId(OrganizationId organizationId);
}

