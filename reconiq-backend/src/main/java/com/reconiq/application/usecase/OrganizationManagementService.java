package com.reconiq.application.usecase;

import com.reconiq.application.dto.CreateOrganizationRequest;
import com.reconiq.application.dto.OrganizationDTO;
import com.reconiq.application.exception.BadRequestException;
import com.reconiq.application.exception.NotFoundException;
import com.reconiq.application.mapper.UserApplicationMapper;
import com.reconiq.domain.model.user.Organization;
import com.reconiq.domain.valueobject.OrganizationId;
import com.reconiq.ports.output.OrganizationRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Organization Management Service
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrganizationManagementService {

    private final OrganizationRepositoryPort organizationRepository;
    private final UserApplicationMapper mapper;

    /**
     * Create new organization
     */
    @Transactional
    public OrganizationDTO createOrganization(CreateOrganizationRequest request) {
        log.info("Creating organization: {}", request.name());

        // Check if code already exists
        if (organizationRepository.existsByCode(request.code())) {
            throw new BadRequestException("Organization code already exists");
        }

        // Create organization
        Organization organization = Organization.create(
                request.name(),
                request.code(),
                request.industry(),
                request.country(),
                request.timezone(),
                request.contactEmail(),
                request.maxUsers()
        );

        // Save organization
        organization = organizationRepository.save(organization);

        log.info("Organization created successfully: {}", request.name());
        return mapper.toDTO(organization);
    }

    /**
     * Get organization by ID
     */
    @Transactional(readOnly = true)
    public OrganizationDTO getOrganizationById(String organizationId) {
        log.debug("Getting organization by ID: {}", organizationId);

        Organization organization = organizationRepository.findById(OrganizationId.of(organizationId))
                .orElseThrow(() -> new NotFoundException("Organization not found with ID: " + organizationId));

        return mapper.toDTO(organization);
    }

    /**
     * Get organization by code
     */
    @Transactional(readOnly = true)
    public OrganizationDTO getOrganizationByCode(String code) {
        log.debug("Getting organization by code: {}", code);

        Organization organization = organizationRepository.findByCode(code)
                .orElseThrow(() -> new NotFoundException("Organization not found with code: " + code));

        return mapper.toDTO(organization);
    }

    /**
     * Get all active organizations
     */
    @Transactional(readOnly = true)
    public List<OrganizationDTO> getAllActiveOrganizations() {
        log.debug("Getting all active organizations");

        List<Organization> organizations = organizationRepository.findAllActive();
        return mapper.toOrgDTOList(organizations);
    }

    /**
     * Update organization
     */
    @Transactional
    public OrganizationDTO updateOrganization(
            String organizationId,
            String name,
            String industry,
            String country,
            String timezone,
            String contactEmail
    ) {
        log.info("Updating organization: {}", organizationId);

        Organization organization = organizationRepository.findById(OrganizationId.of(organizationId))
                .orElseThrow(() -> new NotFoundException("Organization not found"));

        Organization updatedOrganization = organization.update(
                name,
                industry,
                country,
                timezone,
                contactEmail
        );

        updatedOrganization = organizationRepository.save(updatedOrganization);

        return mapper.toDTO(updatedOrganization);
    }

    /**
     * Activate organization
     */
    @Transactional
    public OrganizationDTO activateOrganization(String organizationId) {
        log.info("Activating organization: {}", organizationId);

        Organization organization = organizationRepository.findById(OrganizationId.of(organizationId))
                .orElseThrow(() -> new NotFoundException("Organization not found"));

        Organization updatedOrganization = organization.activate();
        updatedOrganization = organizationRepository.save(updatedOrganization);

        return mapper.toDTO(updatedOrganization);
    }

    /**
     * Deactivate organization
     */
    @Transactional
    public OrganizationDTO deactivateOrganization(String organizationId) {
        log.info("Deactivating organization: {}", organizationId);

        Organization organization = organizationRepository.findById(OrganizationId.of(organizationId))
                .orElseThrow(() -> new NotFoundException("Organization not found"));

        Organization updatedOrganization = organization.deactivate();
        updatedOrganization = organizationRepository.save(updatedOrganization);

        return mapper.toDTO(updatedOrganization);
    }

    /**
     * Delete organization
     */
    @Transactional
    public void deleteOrganization(String organizationId) {
        log.info("Deleting organization: {}", organizationId);

        if (!organizationRepository.findById(OrganizationId.of(organizationId)).isPresent()) {
            throw new NotFoundException("Organization not found");
        }

        organizationRepository.deleteById(OrganizationId.of(organizationId));
    }
}

