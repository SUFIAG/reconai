package com.reconiq.application.usecase;

import com.reconiq.adapters.security.JwtTokenProvider;
import com.reconiq.application.dto.*;
import com.reconiq.application.exception.AuthenticationException;
import com.reconiq.application.exception.BadRequestException;
import com.reconiq.application.mapper.UserApplicationMapper;
import com.reconiq.domain.enums.UserRole;
import com.reconiq.domain.model.user.Organization;
import com.reconiq.domain.model.user.User;
import com.reconiq.domain.valueobject.OrganizationId;
import com.reconiq.ports.output.OrganizationRepositoryPort;
import com.reconiq.ports.output.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Authentication Service
 * Handles user authentication, registration, and token management
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepositoryPort userRepository;
    private final OrganizationRepositoryPort organizationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserApplicationMapper mapper;

    /**
     * Authenticate user and generate tokens
     */
    @Transactional
    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt for email: {}", request.email());

        // Find user by email
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new AuthenticationException("Invalid email or password"));

        // Check if user can login
        if (!user.canLogin()) {
            throw new AuthenticationException("Account is " + user.getStatus() + ". Please contact support.");
        }

        // Verify password
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            // Record failed login
            User updatedUser = user.recordFailedLogin();
            userRepository.save(updatedUser);

            throw new AuthenticationException("Invalid email or password");
        }

        // Record successful login
        User updatedUser = user.recordSuccessfulLogin();
        updatedUser = userRepository.save(updatedUser);

        // Generate tokens
        String accessToken = jwtTokenProvider.generateToken(
                updatedUser.getId().getValue(),
                updatedUser.getEmail(),
                updatedUser.getOrganizationId().getValue(),
                updatedUser.getRole().name()
        );

        String refreshToken = jwtTokenProvider.generateRefreshToken(
                updatedUser.getId().getValue(),
                updatedUser.getEmail()
        );

        log.info("User logged in successfully: {}", request.email());

        return AuthResponse.of(
                accessToken,
                refreshToken,
                jwtTokenProvider.getExpirationInSeconds(),
                mapper.toDTO(updatedUser)
        );
    }

    /**
     * Register new user
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Registration attempt for email: {}", request.email());

        // Check if email already exists
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email already registered");
        }

        // Organization code is required
        String orgCode = request.organizationCode();
        if (orgCode == null || orgCode.trim().isEmpty()) {
            throw new BadRequestException("Organization code is required");
        }

        final String finalOrgCode = orgCode.toUpperCase().trim();

        // Find existing organization OR create new one (multi-tenant dynamic provisioning)
        Organization organization = organizationRepository.findByCode(finalOrgCode)
                .orElseGet(() -> {
                    // Auto-create new organization - first user of this org code
                    log.info("Creating new organization with code: {}", finalOrgCode);

                    // Extract organization name from code or use code as name
                    String orgName = formatOrganizationName(finalOrgCode);

                    Organization newOrg = Organization.create(
                            orgName,
                            finalOrgCode,
                            "General", // default industry
                            "XX", // default country (XX = unknown/international ISO code)
                            "UTC", // default timezone
                            request.email(), // first user's email as contact
                            100 // default max users
                    );

                    return organizationRepository.save(newOrg);
                });

        // Check if organization is active
        if (!organization.getIsActive()) {
            throw new BadRequestException("Organization '" + finalOrgCode + "' is not active. Contact administrator.");
        }

        // Check if organization can add more users
        if (!organization.canAddMoreUsers()) {
            throw new BadRequestException("Organization '" + orgCode + "' has reached maximum user limit ("
                    + organization.getMaxUsers() + " users). Contact administrator.");
        }

        // Hash password
        String passwordHash = passwordEncoder.encode(request.password());

        // Create user
        User user = User.create(
                organization.getId(),
                request.email(),
                passwordHash,
                request.firstName(),
                request.lastName(),
                request.role() != null ? request.role() : UserRole.USER
        );

        // Save user
        user = userRepository.save(user);

        // Increment organization user count
        Organization updatedOrg = organization.incrementUserCount();
        organizationRepository.save(updatedOrg);

        log.info("User registered successfully: {} in organization: {}", user.getEmail(), organization.getName());

        // Generate tokens
        String accessToken = jwtTokenProvider.generateToken(
                user.getId().getValue(),
                user.getEmail(),
                user.getOrganizationId().getValue(),
                user.getRole().name()
        );

        String refreshToken = jwtTokenProvider.generateRefreshToken(
                user.getId().getValue(),
                user.getEmail()
        );

        log.info("User registered successfully: {}", request.email());

        return AuthResponse.of(
                accessToken,
                refreshToken,
                jwtTokenProvider.getExpirationInSeconds(),
                mapper.toDTO(user)
        );
    }

    /**
     * Refresh access token
     */
    @Transactional(readOnly = true)
    public AuthResponse refreshToken(String refreshToken) {
        log.info("Token refresh attempt");

        try {
            // Extract user info from refresh token
            String email = jwtTokenProvider.extractUsername(refreshToken);
            String userId = jwtTokenProvider.extractUserId(refreshToken);
            String tokenType = jwtTokenProvider.extractTokenType(refreshToken);

            // Validate token type
            if (!"refresh".equals(tokenType)) {
                throw new AuthenticationException("Invalid token type");
            }

            // Validate token
            if (jwtTokenProvider.isTokenExpired(refreshToken)) {
                throw new AuthenticationException("Refresh token expired");
            }

            // Find user
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new AuthenticationException("User not found"));

            // Check if user can login
            if (!user.canLogin()) {
                throw new AuthenticationException("Account is " + user.getStatus());
            }

            // Generate new access token
            String newAccessToken = jwtTokenProvider.generateToken(
                    user.getId().getValue(),
                    user.getEmail(),
                    user.getOrganizationId().getValue(),
                    user.getRole().name()
            );

            log.info("Token refreshed successfully for user: {}", email);

            return AuthResponse.of(
                    newAccessToken,
                    refreshToken,
                    jwtTokenProvider.getExpirationInSeconds(),
                    mapper.toDTO(user)
            );

        } catch (Exception e) {
            log.error("Token refresh failed", e);
            throw new AuthenticationException("Invalid or expired refresh token");
        }
    }

    /**
     * Logout (invalidate token)
     * Note: For MVP, we rely on token expiration
     * In production, implement token blacklisting with Redis
     */
    public void logout(String userId) {
        log.info("User logged out: {}", userId);
        // TODO: Implement token blacklisting with Redis
    }

    /**
     * Helper method to format organization name from code
     * Converts: "ABC-BANK" -> "ABC Bank"
     * Converts: "ENTERPRISE_CORP" -> "Enterprise Corp"
     * Converts: "RECONIQ" -> "Reconiq"
     */
    private String formatOrganizationName(String code) {
        if (code == null || code.isEmpty()) {
            return "Unknown Organization";
        }

        // Replace underscores and hyphens with spaces
        String formatted = code.replace("_", " ").replace("-", " ");

        // Capitalize first letter of each word, lowercase the rest
        String[] words = formatted.split("\\s+");
        StringBuilder result = new StringBuilder();

        for (String word : words) {
            if (!word.isEmpty()) {
                if (result.length() > 0) {
                    result.append(" ");
                }
                result.append(word.charAt(0))
                      .append(word.substring(1).toLowerCase());
            }
        }

        return result.toString();
    }
}

