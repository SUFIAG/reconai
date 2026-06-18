package com.reconiq;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Utility to generate BCrypt password hashes
 * Run this test to generate password hashes
 */
public class PasswordHashGenerator {

    @Test
    public void generatePasswordHash() {
        String password = "Admin@123";
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10); // Strength 10 (matches SecurityConfig)

        String hash = encoder.encode(password);

        System.out.println("========================================");
        System.out.println("Password: " + password);
        System.out.println("BCrypt Hash (strength 10):");
        System.out.println(hash);
        System.out.println("========================================");
        System.out.println("\nSQL UPDATE statement:");
        System.out.println("UPDATE users SET password_hash = '" + hash + "', failed_login_attempts = 0, locked_until = NULL, status = 'ACTIVE' WHERE email = 'admin@reconiq.com';");
        System.out.println("========================================");

        // Verify the hash
        boolean matches = encoder.matches(password, hash);
        System.out.println("\nVerification: " + (matches ? "✓ PASS" : "✗ FAIL"));

        // Test with "password" as well
        String password2 = "password";
        String hash2 = encoder.encode(password2);
        System.out.println("\n========================================");
        System.out.println("Password: " + password2);
        System.out.println("BCrypt Hash (strength 10):");
        System.out.println(hash2);
        System.out.println("========================================");

        // Verify V9 hash
        String v9Hash = "$2a$10$dXJ3SW6G7P1SBcDqdbeuIehPyQ17nu0dUukUo0tLEqf2XxXdz5IjW";
        boolean v9Matches = encoder.matches("password", v9Hash);
        System.out.println("\nV9 Hash verification for 'password': " + (v9Matches ? "✓ PASS" : "✗ FAIL"));
    }
}

