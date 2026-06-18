package com.reconiq.adapters.output.persistence.adapter;

import com.reconiq.adapters.output.persistence.mapper.UserPersistenceMapper;
import com.reconiq.adapters.output.persistence.repository.JpaUserRepository;
import com.reconiq.domain.model.user.User;
import com.reconiq.domain.valueobject.OrganizationId;
import com.reconiq.domain.valueobject.UserId;
import com.reconiq.ports.output.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * User repository adapter
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final JpaUserRepository jpaRepository;
    private final UserPersistenceMapper mapper;

    @Override
    @Transactional
    public User save(User user) {
        log.debug("Saving user: {}", user.getEmail());

        // Check if user already exists to avoid NonUniqueObjectException
        var existingEntity = jpaRepository.findById(user.getId().getValue());

        if (existingEntity.isPresent()) {
            // Update existing entity
            var entity = existingEntity.get();
            mapper.updateEntity(entity, user);
            var saved = jpaRepository.save(entity);
            return mapper.toDomain(saved);
        } else {
            // Create new entity
            var entity = mapper.toEntity(user);
            var saved = jpaRepository.save(entity);
            return mapper.toDomain(saved);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(UserId id) {
        return jpaRepository.findById(id.getValue())
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return jpaRepository.findByEmail(email.toLowerCase())
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findByOrganizationId(OrganizationId organizationId) {
        var entities = jpaRepository.findByOrganizationId(organizationId.getValue());
        return mapper.toDomainList(entities);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email.toLowerCase());
    }

    @Override
    @Transactional
    public void deleteById(UserId id) {
        log.debug("Deleting user: {}", id.getValue());
        jpaRepository.deleteById(id.getValue());
    }

    @Override
    @Transactional(readOnly = true)
    public long countByOrganizationId(OrganizationId organizationId) {
        return jpaRepository.countByOrganizationId(organizationId.getValue());
    }
}

