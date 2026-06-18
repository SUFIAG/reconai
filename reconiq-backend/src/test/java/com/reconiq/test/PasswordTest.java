package com.reconiq.test;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

        String dbHash = "$2a$10$dXJ3SW6G7P1SBcDqdbeuIehPyQ17nu0dUukUo0tLEqf2XxXdz5IjW";

        System.out.println("Testing password hash from database:");
        System.out.println("Hash: " + dbHash);
        System.out.println();

        String[] testPasswords = {"password", "admin", "Admin@123", "admin123"};

        for (String pwd : testPasswords) {
            boolean matches = encoder.matches(pwd, dbHash);
            System.out.println("Testing '" + pwd + "': " + (matches ? "✓ MATCH" : "✗ NO MATCH"));
        }
    }
}

