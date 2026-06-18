package com.reconiq.adapters.output.persistence.repository;

import com.reconiq.adapters.output.persistence.entity.OrganizationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository for Organization entity
 */
@Repository
public interface JpaOrganizationRepository extends JpaRepository<OrganizationEntity, String> {

    Optional<OrganizationEntity> findByCode(String code);

    List<OrganizationEntity> findByIsActiveTrue();

    boolean existsByCode(String code);
}

