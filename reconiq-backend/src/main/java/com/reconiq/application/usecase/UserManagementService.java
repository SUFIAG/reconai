package com.reconiq.application.usecase;

import com.reconiq.application.dto.UserDTO;
import com.reconiq.application.exception.BadRequestException;
import com.reconiq.application.exception.NotFoundException;
import com.reconiq.application.mapper.UserApplicationMapper;
import com.reconiq.domain.enums.UserRole;
import com.reconiq.domain.model.user.User;
import com.reconiq.domain.valueobject.OrganizationId;
import com.reconiq.domain.valueobject.UserId;
import com.reconiq.ports.output.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * User Management Service
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserManagementService {

    private final UserRepositoryPort userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserApplicationMapper mapper;

    /**
     * Get user by ID
     */
    @Transactional(readOnly = true)
    public UserDTO getUserById(String userId) {
        log.debug("Getting user by ID: {}", userId);

        User user = userRepository.findById(UserId.of(userId))
                .orElseThrow(() -> new NotFoundException("User not found with ID: " + userId));

        return mapper.toDTO(user);
    }

    /**
     * Get user by email
     */
    @Transactional(readOnly = true)
    public UserDTO getUserByEmail(String email) {
        log.debug("Getting user by email: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found with email: " + email));

        return mapper.toDTO(user);
    }

    /**
     * Get all users in organization
     */
    @Transactional(readOnly = true)
    public List<UserDTO> getUsersByOrganization(String organizationId) {
        log.debug("Getting users for organization: {}", organizationId);

        List<User> users = userRepository.findByOrganizationId(OrganizationId.of(organizationId));
        return mapper.toDTOList(users);
    }

    /**
     * Update user profile
     */
    @Transactional
    public UserDTO updateProfile(String userId, String firstName, String lastName) {
        log.info("Updating profile for user: {}", userId);

        User user = userRepository.findById(UserId.of(userId))
                .orElseThrow(() -> new NotFoundException("User not found"));

        User updatedUser = user.updateProfile(firstName, lastName);
        updatedUser = userRepository.save(updatedUser);

        return mapper.toDTO(updatedUser);
    }

    /**
     * Change user role
     */
    @Transactional
    public UserDTO changeUserRole(String userId, UserRole newRole) {
        log.info("Changing role for user: {} to {}", userId, newRole);

        User user = userRepository.findById(UserId.of(userId))
                .orElseThrow(() -> new NotFoundException("User not found"));

        User updatedUser = user.changeRole(newRole);
        updatedUser = userRepository.save(updatedUser);

        return mapper.toDTO(updatedUser);
    }

    /**
     * Activate user
     */
    @Transactional
    public UserDTO activateUser(String userId) {
        log.info("Activating user: {}", userId);

        User user = userRepository.findById(UserId.of(userId))
                .orElseThrow(() -> new NotFoundException("User not found"));

        User updatedUser = user.activate();
        updatedUser = userRepository.save(updatedUser);

        return mapper.toDTO(updatedUser);
    }

    /**
     * Deactivate user
     */
    @Transactional
    public UserDTO deactivateUser(String userId) {
        log.info("Deactivating user: {}", userId);

        User user = userRepository.findById(UserId.of(userId))
                .orElseThrow(() -> new NotFoundException("User not found"));

        User updatedUser = user.deactivate();
        updatedUser = userRepository.save(updatedUser);

        return mapper.toDTO(updatedUser);
    }

    /**
     * Change password
     */
    @Transactional
    public void changePassword(String userId, String currentPassword, String newPassword) {
        log.info("Changing password for user: {}", userId);

        User user = userRepository.findById(UserId.of(userId))
                .orElseThrow(() -> new NotFoundException("User not found"));

        // Verify current password
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }

        // Hash new password
        String newPasswordHash = passwordEncoder.encode(newPassword);

        // Create new user with updated password (immutability pattern)
        User updatedUser = User.reconstitute(
                user.getId(),
                user.getOrganizationId(),
                user.getEmail(),
                newPasswordHash,
                user.getFirstName(),
                user.getLastName(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                user.getLastLoginAt(),
                user.getFailedLoginAttempts(),
                user.getLockedUntil(),
                user.getProfilePictureUrl()
        );

        userRepository.save(updatedUser);
        log.info("Password changed successfully for user: {}", userId);
    }

    /**
     * Update profile picture
     */
    @Transactional
    public UserDTO updateProfilePicture(String userId, String profilePictureUrl) {
        log.info("Updating profile picture for user: {}", userId);

        User user = userRepository.findById(UserId.of(userId))
                .orElseThrow(() -> new NotFoundException("User not found"));

        User updatedUser = user.updateProfilePicture(profilePictureUrl);
        updatedUser = userRepository.save(updatedUser);

        return mapper.toDTO(updatedUser);
    }

    /**
     * Delete user
     */
    @Transactional
    public void deleteUser(String userId) {
        log.info("Deleting user: {}", userId);

        if (!userRepository.findById(UserId.of(userId)).isPresent()) {
            throw new NotFoundException("User not found");
        }

        userRepository.deleteById(UserId.of(userId));
    }
}

