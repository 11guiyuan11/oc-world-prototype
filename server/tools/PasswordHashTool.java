import org.springframework.security.crypto.bcrypt.BCrypt;

public class PasswordHashTool {
    public static void main(String[] args) {
        String admin = BCrypt.hashpw("Admin@123456", BCrypt.gensalt(10));
        String demo = BCrypt.hashpw("Demo@123456", BCrypt.gensalt(10));
        System.out.println("ADMIN=" + admin);
        System.out.println("DEMO=" + demo);
    }
}
