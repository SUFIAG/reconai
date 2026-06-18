package com.reconiq.adapters.output.persistence.repository;

import com.reconiq.adapters.output.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository for User entity
 */
@Repository
public interface JpaUserRepository extends JpaRepository<UserEntity, String> {

    Optional<UserEntity> findByEmail(String email);

    List<UserEntity> findByOrganizationId(String organizationId);

    boolean existsByEmail(String email);

    long countByOrganizationId(String organizationId);
}

