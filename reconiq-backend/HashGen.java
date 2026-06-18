import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
public class HashGen {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
        String password = "Admin@123";
        String hash = encoder.encode(password);
        System.out.println("Password: " + password);
        System.out.println("New Hash: " + hash);
        System.out.println("Verification: " + encoder.matches(password, hash));
        String dbHash = "$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYVbHNlvXm6";
        System.out.println("\nTesting DB hash:");
        System.out.println("DB Hash: " + dbHash);
        System.out.println("Matches 'Admin@123': " + encoder.matches("Admin@123", dbHash));
        System.out.println("Matches 'admin': " + encoder.matches("admin", dbHash));
    }
}
