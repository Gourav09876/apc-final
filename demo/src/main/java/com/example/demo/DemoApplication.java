package com.example.demo;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    /**
     * This method will run automatically when the application starts.
     * It's used to populate the database with initial data.
     */
    @Bean
    public CommandLineRunner initialUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            // Check if the admin user already exists to avoid creating duplicates
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                // IMPORTANT: Always encode passwords before saving!
                admin.setPassword(passwordEncoder.encode("adminpass"));
                admin.setRole("ROLE_ADMIN");
                userRepository.save(admin);
                System.out.println(">>> Created admin user: admin / adminpass");
            }

            // Check if the student user already exists
            if (userRepository.findByUsername("student").isEmpty()) {
                User student = new User();
                student.setUsername("student");
                student.setPassword(passwordEncoder.encode("studentpass"));
                student.setRole("ROLE_STUDENT");
                userRepository.save(student);
                System.out.println(">>> Created student user: student / studentpass");
            }
        };
    }
}