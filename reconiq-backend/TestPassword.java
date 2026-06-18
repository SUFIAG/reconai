import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class TestPassword {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

        // The hash from database
        String storedHash = "$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYVbHNlvXm6";

        // Test passwords
        String[] passwords = {"Admin@123", "admin", "password", "Admin123", "admin@123"};

        System.out.println("Testing password matches:");
        System.out.println("Stored hash: " + storedHash);
        System.out.println();

        for (String pwd : passwords) {
            boolean matches = encoder.matches(pwd, storedHash);
            System.out.println("Password '" + pwd + "': " + (matches ? "✓ MATCHES" : "✗ DOES NOT MATCH"));
        }

        System.out.println("\nGenerating new hash for 'Admin@123':");
        String newHash = encoder.encode("Admin@123");
        System.out.println(newHash);
        System.out.println("Verify: " + encoder.matches("Admin@123", newHash));
    }
}

