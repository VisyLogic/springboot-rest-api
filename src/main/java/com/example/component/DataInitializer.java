package com.example.component;

import com.example.model.User;
import com.example.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;

    public DataInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Initialize sample data
        User user1 = new User(null, "John Doe", "john.doe@example.com", "1234567890", "123 Main St, New York");
        User user2 = new User(null, "Jane Smith", "jane.smith@example.com", "0987654321", "456 Oak Ave, Los Angeles");
        User user3 = new User(null, "Bob Johnson", "bob.johnson@example.com", "5555555555", "789 Pine Rd, Chicago");
        User user4 = new User(null, "Alice Williams", "alice.williams@example.com", "4444444444", "321 Elm St, Houston");

        userRepository.save(user1);
        userRepository.save(user2);
        userRepository.save(user3);
        userRepository.save(user4);

        System.out.println("✅ Sample data initialized successfully!");
        System.out.println("📚 Swagger API Documentation: http://localhost:8080/swagger-ui.html");
        System.out.println("📖 API Docs JSON: http://localhost:8080/api-docs");
        System.out.println("🗄️  H2 Database Console: http://localhost:8080/h2-console");
    }

}

