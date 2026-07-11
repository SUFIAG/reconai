package com.reconiq.application.usecase;

import com.reconiq.adapters.output.persistence.repository.JpaUserRepository;
import com.reconiq.application.dto.TwoFactorSetupDTO;
import com.reconiq.application.exception.NotFoundException;
import com.reconiq.domain.model.user.User;
import com.reconiq.domain.valueobject.UserId;
import com.reconiq.ports.output.UserRepositoryPort;
import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import com.warrenstrange.googleauth.GoogleAuthenticatorQRGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Arrays;
import java.util.stream.IntStream;

/**
 * Service for Two-Factor Authentication operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TwoFactorAuthenticationService {

    private final UserRepositoryPort userRepository;
    private final JpaUserRepository jpaUserRepository;
    private final GoogleAuthenticator googleAuthenticator = new GoogleAuthenticator();
    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Generate 2FA setup for a user
     */
    @Transactional
    public TwoFactorSetupDTO generateTwoFactorSetup(String userId, String userEmail) {
        log.info("Generating 2FA setup for user: {}", userId);

        // Generate secret key
        GoogleAuthenticatorKey key = googleAuthenticator.createCredentials();
        String secret = key.getKey();

        // Generate QR code URL
        String qrCodeUrl = GoogleAuthenticatorQRGenerator.getOtpAuthURL(
                "ReconIQ",
                userEmail,
                key
        );

        // Generate backup codes
        String[] backupCodes = generateBackupCodes(8);

        log.info("2FA setup generated for user: {}", userId);

        return TwoFactorSetupDTO.builder()
                .userId(userId)
                .secret(secret)
                .qrCodeUrl(qrCodeUrl)
                .backupCodes(backupCodes)
                .build();
    }

    /**
     * Enable 2FA for a user
     */
    @Transactional
    public void enableTwoFactor(String userId, String secret, String verificationCode) {
        log.info("Enabling 2FA for user: {}", userId);

        // Verify the code first
        if (!verifyTwoFactorCode(secret, verificationCode)) {
            throw new IllegalArgumentException("Invalid verification code");
        }

        // Get user
        User user = userRepository.findById(UserId.of(userId))
                .orElseThrow(() -> new NotFoundException("User not found"));

        // Generate backup codes
        String[] backupCodes = generateBackupCodes(8);
        String backupCodesJson = String.join(",", backupCodes);

        // Enable 2FA
        User updatedUser = user.enableTwoFactor(secret, backupCodesJson);
        userRepository.save(updatedUser);

        log.info("2FA enabled for user: {}", userId);
    }

    /**
     * Disable 2FA for a user
     */
    @Transactional
    public void disableTwoFactor(String userId) {
        log.info("Disabling 2FA for user: {}", userId);

        User user = userRepository.findById(UserId.of(userId))
                .orElseThrow(() -> new NotFoundException("User not found"));

        User updatedUser = user.disableTwoFactor();
        userRepository.save(updatedUser);

        log.info("2FA disabled for user: {}", userId);
    }

    /**
     * Verify 2FA code
     */
    public boolean verifyTwoFactorCode(String secret, String code) {
        try {
            int codeInt = Integer.parseInt(code);
            return googleAuthenticator.authorize(secret, codeInt);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Verify 2FA code or backup code
     */
    @Transactional
    public boolean verifyTwoFactorCodeOrBackup(String userId, String code) {
        var userEntity = jpaUserRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        // Try regular TOTP code first
        if (userEntity.getTwoFactorSecret() != null) {
            if (verifyTwoFactorCode(userEntity.getTwoFactorSecret(), code)) {
                return true;
            }
        }

        // Try backup codes
        if (userEntity.getTwoFactorBackupCodes() != null) {
            String[] backupCodes = userEntity.getTwoFactorBackupCodes().split(",");
            if (Arrays.asList(backupCodes).contains(code)) {
                // Remove used backup code
                String[] remainingCodes = Arrays.stream(backupCodes)
                        .filter(bc -> !bc.equals(code))
                        .toArray(String[]::new);
                userEntity.setTwoFactorBackupCodes(String.join(",", remainingCodes));
                jpaUserRepository.save(userEntity);
                return true;
            }
        }

        return false;
    }

    /**
     * Generate backup codes
     */
    private String[] generateBackupCodes(int count) {
        return IntStream.range(0, count)
                .mapToObj(i -> generateBackupCode())
                .toArray(String[]::new);
    }

    /**
     * Generate a single backup code (8 digits)
     */
    private String generateBackupCode() {
        int code = secureRandom.nextInt(90000000) + 10000000; // 8-digit code
        return String.valueOf(code);
    }
}

