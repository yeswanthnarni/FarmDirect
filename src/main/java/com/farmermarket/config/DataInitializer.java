package com.farmermarket.config;

import com.farmermarket.model.User;
import com.farmermarket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Create default admin if not exists
        if (!userRepository.existsByEmail("admin@farmermarket.com")) {
            User admin = new User();
            admin.setFullName("Platform Admin");
            admin.setEmail("admin@farmermarket.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setPhone("9999999999");
            admin.setAddress("Platform HQ");
            admin.setRole(User.Role.ADMIN);
            admin.setStatus(User.AccountStatus.APPROVED);
            userRepository.save(admin);
            System.out.println("✅ Default admin created: admin@farmermarket.com / admin123");
        }
    }
}
