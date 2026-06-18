package com.reconiq.adapters.output.persistence.adapter;

import com.reconiq.adapters.output.persistence.mapper.OrganizationPersistenceMapper;
import com.reconiq.adapters.output.persistence.repository.JpaOrganizationRepository;
import com.reconiq.domain.model.user.Organization;
import com.reconiq.domain.valueobject.OrganizationId;
import com.reconiq.ports.output.OrganizationRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Organization repository adapter
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrganizationRepositoryAdapter implements OrganizationRepositoryPort {

    private final JpaOrganizationRepository jpaRepository;
    private final OrganizationPersistenceMapper mapper;

    @Override
    @Transactional
    public Organization save(Organization organization) {
        log.debug("Saving organization: {}", organization.getName());
        var entity = mapper.toEntity(organization);
        var saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Organization> findById(OrganizationId id) {
        return jpaRepository.findById(id.getValue())
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Organization> findByCode(String code) {
        return jpaRepository.findByCode(code.toUpperCase())
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Organization> findAllActive() {
        var entities = jpaRepository.findByIsActiveTrue();
        return mapper.toDomainList(entities);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByCode(String code) {
        return jpaRepository.existsByCode(code.toUpperCase());
    }

    @Override
    @Transactional
    public void deleteById(OrganizationId id) {
        log.debug("Deleting organization: {}", id.getValue());
        jpaRepository.deleteById(id.getValue());
    }
}

