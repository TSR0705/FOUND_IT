import com.foundit.utils.ApiClient;
import com.foundit.models.User;

public class TestApiClient {
    public static void main(String[] args) {
        try {
            System.out.println("Testing ApiClient directly...");
            
            // Create ApiClient instance
            ApiClient client = new ApiClient();
            System.out.println("Mock mode: " + client.isMockMode());
            
            // Test registration with a unique email
            String email = "directtest" + System.currentTimeMillis() + "@srmist.edu.in";
            System.out.println("Testing registration with email: " + email);
            boolean registered = client.register("directtest", email, "password123");
            System.out.println("Registration successful: " + registered);
            
            // Test login
            System.out.println("Testing login...");
            User user = client.login(email, "password123");
            if (user != null) {
                System.out.println("Login successful for user: " + user.getUsername());
            } else {
                System.out.println("Login failed");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}