package com.reconiq.adapters.input.rest.controller;

import com.reconiq.application.dto.CreateOrganizationRequest;
import com.reconiq.application.dto.OrganizationDTO;
import com.reconiq.application.usecase.OrganizationManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Organization Management REST Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/organizations")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Organization Management", description = "Organization management endpoints")
public class OrganizationController {

    private final OrganizationManagementService organizationManagementService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create organization", description = "Create a new organization (Admin only)")
    public ResponseEntity<OrganizationDTO> createOrganization(
            @Valid @RequestBody CreateOrganizationRequest request
    ) {
        log.info("Create organization request: {}", request.name());
        OrganizationDTO organization = organizationManagementService.createOrganization(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(organization);
    }

    @GetMapping("/{organizationId}")
    @Operation(summary = "Get organization by ID", description = "Retrieve organization details by ID")
    public ResponseEntity<OrganizationDTO> getOrganizationById(@PathVariable String organizationId) {
        log.info("Get organization request for ID: {}", organizationId);
        OrganizationDTO organization = organizationManagementService.getOrganizationById(organizationId);
        return ResponseEntity.ok(organization);
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "Get organization by code", description = "Retrieve organization details by code")
    public ResponseEntity<OrganizationDTO> getOrganizationByCode(@PathVariable String code) {
        log.info("Get organization request for code: {}", code);
        OrganizationDTO organization = organizationManagementService.getOrganizationByCode(code);
        return ResponseEntity.ok(organization);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all active organizations", description = "Retrieve all active organizations (Admin only)")
    public ResponseEntity<List<OrganizationDTO>> getAllActiveOrganizations() {
        log.info("Get all active organizations request");
        List<OrganizationDTO> organizations = organizationManagementService.getAllActiveOrganizations();
        return ResponseEntity.ok(organizations);
    }

    @PutMapping("/{organizationId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update organization", description = "Update organization details (Admin only)")
    public ResponseEntity<OrganizationDTO> updateOrganization(
            @PathVariable String organizationId,
            @RequestBody Map<String, String> request
    ) {
        log.info("Update organization request for ID: {}", organizationId);
        OrganizationDTO organization = organizationManagementService.updateOrganization(
                organizationId,
                request.get("name"),
                request.get("industry"),
                request.get("country"),
                request.get("timezone"),
                request.get("contactEmail")
        );
        return ResponseEntity.ok(organization);
    }

    @PutMapping("/{organizationId}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activate organization", description = "Activate organization (Admin only)")
    public ResponseEntity<OrganizationDTO> activateOrganization(@PathVariable String organizationId) {
        log.info("Activate organization request for ID: {}", organizationId);
        OrganizationDTO organization = organizationManagementService.activateOrganization(organizationId);
        return ResponseEntity.ok(organization);
    }

    @PutMapping("/{organizationId}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Deactivate organization", description = "Deactivate organization (Admin only)")
    public ResponseEntity<OrganizationDTO> deactivateOrganization(@PathVariable String organizationId) {
        log.info("Deactivate organization request for ID: {}", organizationId);
        OrganizationDTO organization = organizationManagementService.deactivateOrganization(organizationId);
        return ResponseEntity.ok(organization);
    }

    @DeleteMapping("/{organizationId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete organization", description = "Delete organization (Admin only)")
    public ResponseEntity<Void> deleteOrganization(@PathVariable String organizationId) {
        log.info("Delete organization request for ID: {}", organizationId);
        organizationManagementService.deleteOrganization(organizationId);
        return ResponseEntity.noContent().build();
    }
}

