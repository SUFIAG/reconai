package com.reconiq;

import com.reconiq.domain.model.user.User;
import com.reconiq.ports.output.UserRepositoryPort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

/**
 * Diagnostic test to verify admin user login
 */
@SpringBootTest
@ActiveProfiles("test")
public class AdminLoginDiagnosticTest {

    @Autowired(required = false)
    private UserRepositoryPort userRepository;

    @Autowired(required = false)
    private PasswordEncoder passwordEncoder;

    @Test
    public void diagnoseAdminLogin() {
        System.out.println("\n========================================");
        System.out.println("ADMIN LOGIN DIAGNOSTIC TEST");
        System.out.println("========================================\n");

        if (userRepository == null) {
            System.out.println("❌ UserRepository not available (normal for unit test)");
            System.out.println("   Run this test with Spring Boot context to diagnose database");
            return;
        }

        if (passwordEncoder == null) {
            System.out.println("❌ PasswordEncoder not available");
            return;
        }

        // Find admin user
        System.out.println("1. Checking if admin user exists...");
        var userOpt = userRepository.findByEmail("admin@reconiq.com");

        if (userOpt.isEmpty()) {
            System.out.println("   ❌ Admin user NOT FOUND in database!");
            System.out.println("   → Run Flyway migrations to create admin user");
            return;
        }

        User user = userOpt.get();
        System.out.println("   ✓ Admin user found");
        System.out.println("   Email: " + user.getEmail());
        System.out.println("   Status: " + user.getStatus());
        System.out.println("   Role: " + user.getRole());
        System.out.println("   Failed attempts: " + user.getFailedLoginAttempts());
        System.out.println("   Can login: " + user.canLogin());

        // Check password hash
        System.out.println("\n2. Checking password hash...");
        String storedHash = user.getPasswordHash();
        System.out.println("   Stored hash: " + storedHash);

        // Extract BCrypt strength from hash
        if (storedHash.startsWith("$2a$")) {
            String strength = storedHash.substring(4, storedHash.indexOf('$', 4));
            System.out.println("   BCrypt strength: " + strength);

            if (!"10".equals(strength)) {
                System.out.println("   ⚠️  WARNING: Hash strength (" + strength + ") doesn't match SecurityConfig (10)");
                System.out.println("   → This will cause login failures!");
            } else {
                System.out.println("   ✓ Hash strength matches SecurityConfig");
            }
        }

        // Test passwords
        System.out.println("\n3. Testing passwords...");
        String[] testPasswords = {"Admin@123", "password", "admin", "admin123"};

        for (String pwd : testPasswords) {
            boolean matches = passwordEncoder.matches(pwd, storedHash);
            System.out.println("   " + (matches ? "✓" : "✗") + " Password '" + pwd + "': " + (matches ? "MATCHES" : "DOES NOT MATCH"));
        }

        System.out.println("\n========================================");
        System.out.println("DIAGNOSIS COMPLETE");
        System.out.println("========================================\n");
    }
}

