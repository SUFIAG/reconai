package com.reconiq.adapters.input.rest.controller;

import com.reconiq.application.dto.TwoFactorSetupDTO;
import com.reconiq.application.usecase.TwoFactorAuthenticationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for Two-Factor Authentication operations
 */
@RestController
@RequestMapping("/api/v1/auth/2fa")
@RequiredArgsConstructor
@Slf4j
public class TwoFactorAuthenticationController {

    private final TwoFactorAuthenticationService twoFactorService;

    /**
     * Generate 2FA setup (QR code, secret, backup codes)
     */
    @PostMapping("/setup")
    public ResponseEntity<TwoFactorSetupDTO> setup(Authentication authentication) {
        var userId = authentication.getName();
        var userEmail = (String) ((Map<String, Object>) authentication.getDetails()).getOrDefault("email", userId);

        log.info("2FA setup requested for user: {}", userId);

        var setup = twoFactorService.generateTwoFactorSetup(userId, userEmail);
        return ResponseEntity.ok(setup);
    }

    /**
     * Enable 2FA after user scans QR and provides verification code
     */
    @PostMapping("/enable")
    public ResponseEntity<Map<String, String>> enable(
            @RequestBody Map<String, String> request,
            Authentication authentication
    ) {
        var userId = authentication.getName();
        var secret = request.get("secret");
        var code = request.get("code");

        log.info("Enabling 2FA for user: {}", userId);

        twoFactorService.enableTwoFactor(userId, secret, code);

        return ResponseEntity.ok(Map.of(
                "message", "Two-factor authentication enabled successfully"
        ));
    }

    /**
     * Disable 2FA
     */
    @PostMapping("/disable")
    public ResponseEntity<Map<String, String>> disable(Authentication authentication) {
        var userId = authentication.getName();

        log.info("Disabling 2FA for user: {}", userId);

        twoFactorService.disableTwoFactor(userId);

        return ResponseEntity.ok(Map.of(
                "message", "Two-factor authentication disabled successfully"
        ));
    }

    /**
     * Verify 2FA code
     */
    @PostMapping("/verify")
    public ResponseEntity<Map<String, Boolean>> verify(
            @RequestBody Map<String, String> request,
            Authentication authentication
    ) {
        var userId = authentication.getName();
        var code = request.get("code");

        log.debug("Verifying 2FA code for user: {}", userId);

        boolean isValid = twoFactorService.verifyTwoFactorCodeOrBackup(userId, code);

        return ResponseEntity.ok(Map.of("valid", isValid));
    }
}

