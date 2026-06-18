import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Utility to generate BCrypt password hashes
 * Run this to generate a new password hash for any password
 *
 * Usage:
 * 1. Compile: javac -cp "target/classes;%USERPROFILE%\.m2\repository\org\springframework\security\spring-security-crypto\6.2.4\spring-security-crypto-6.2.4.jar" GenerateHash.java
 * 2. Run: java -cp ".;target/classes;%USERPROFILE%\.m2\repository\org\springframework\security\spring-security-crypto\6.2.4\spring-security-crypto-6.2.4.jar" GenerateHash [password]
 */
public class GenerateHash {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: java GenerateHash <password>");
            System.out.println("Example: java GenerateHash Admin@123");
            System.exit(1);
        }

        String password = args[0];
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10); // Strength 10 (matches SecurityConfig)

        String hash = encoder.encode(password);

        System.out.println("========================================");
        System.out.println("Password: " + password);
        System.out.println("BCrypt Hash (strength 10):");
        System.out.println(hash);
        System.out.println("========================================");
        System.out.println("\nSQL UPDATE statement:");
        System.out.println("UPDATE users SET password_hash = '" + hash + "' WHERE email = 'admin@reconiq.com';");
        System.out.println("========================================");

        // Verify the hash
        boolean matches = encoder.matches(password, hash);
        System.out.println("\nVerification: " + (matches ? "✓ PASS" : "✗ FAIL"));
    }
}

