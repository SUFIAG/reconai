package com.reconiq.adapters.input.rest.controller;

import com.reconiq.application.dto.UserDTO;
import com.reconiq.application.usecase.UserManagementService;
import com.reconiq.domain.enums.UserRole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * User Management REST Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "User Management", description = "User management endpoints")
public class UserController {

    private final UserManagementService userManagementService;

    @GetMapping("/{userId}")
    @Operation(summary = "Get user by ID", description = "Retrieve user details by user ID")
    public ResponseEntity<UserDTO> getUserById(@PathVariable String userId) {
        log.info("Get user request for ID: {}", userId);
        UserDTO user = userManagementService.getUserById(userId);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Get user by email", description = "Retrieve user details by email")
    public ResponseEntity<UserDTO> getUserByEmail(@PathVariable String email) {
        log.info("Get user request for email: {}", email);
        UserDTO user = userManagementService.getUserByEmail(email);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/organization/{organizationId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('REVIEWER')")
    @Operation(summary = "Get users by organization", description = "Retrieve all users in an organization")
    public ResponseEntity<List<UserDTO>> getUsersByOrganization(@PathVariable String organizationId) {
        log.info("Get users request for organization: {}", organizationId);
        List<UserDTO> users = userManagementService.getUsersByOrganization(organizationId);
        return ResponseEntity.ok(users);
    }

    @PutMapping("/{userId}/profile")
    @Operation(summary = "Update user profile", description = "Update user first name and last name")
    public ResponseEntity<UserDTO> updateProfile(
            @PathVariable String userId,
            @RequestBody Map<String, String> request
    ) {
        log.info("Update profile request for user: {}", userId);
        UserDTO user = userManagementService.updateProfile(
                userId,
                request.get("firstName"),
                request.get("lastName")
        );
        return ResponseEntity.ok(user);
    }

    @PutMapping("/{userId}/role")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Change user role", description = "Update user role (Admin only)")
    public ResponseEntity<UserDTO> changeUserRole(
            @PathVariable String userId,
            @RequestBody Map<String, String> request
    ) {
        log.info("Change role request for user: {}", userId);
        UserRole newRole = UserRole.valueOf(request.get("role"));
        UserDTO user = userManagementService.changeUserRole(userId, newRole);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/{userId}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activate user", description = "Activate user account (Admin only)")
    public ResponseEntity<UserDTO> activateUser(@PathVariable String userId) {
        log.info("Activate user request for: {}", userId);
        UserDTO user = userManagementService.activateUser(userId);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/{userId}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Deactivate user", description = "Deactivate user account (Admin only)")
    public ResponseEntity<UserDTO> deactivateUser(@PathVariable String userId) {
        log.info("Deactivate user request for: {}", userId);
        UserDTO user = userManagementService.deactivateUser(userId);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/{userId}/password")
    @Operation(summary = "Change password", description = "Change user password")
    public ResponseEntity<Void> changePassword(
            @PathVariable String userId,
            @RequestBody Map<String, String> request
    ) {
        log.info("Change password request for user: {}", userId);
        userManagementService.changePassword(
                userId,
                request.get("currentPassword"),
                request.get("newPassword")
        );
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{userId}/profile-picture")
    @Operation(summary = "Update profile picture", description = "Update user profile picture URL")
    public ResponseEntity<UserDTO> updateProfilePicture(
            @PathVariable String userId,
            @RequestBody Map<String, String> request
    ) {
        log.info("Update profile picture request for user: {}", userId);
        UserDTO user = userManagementService.updateProfilePicture(
                userId,
                request.get("profilePictureUrl")
        );
        return ResponseEntity.ok(user);
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete user", description = "Delete user account (Admin only)")
    public ResponseEntity<Void> deleteUser(@PathVariable String userId) {
        log.info("Delete user request for: {}", userId);
        userManagementService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }
}

