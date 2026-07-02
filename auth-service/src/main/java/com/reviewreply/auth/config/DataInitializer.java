package com.reviewreply.auth.config;

import com.reviewreply.common.enums.Role;
import com.reviewreply.auth.entity.User;
import com.reviewreply.auth.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("!test")
public class DataInitializer {

    @Bean
    CommandLineRunner initSuperAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (!userRepository.existsByUsername("superadmin")) {
                User admin = new User();
                admin.setUsername("superadmin");
                admin.setEmail("admin@reviewreply.com");
                admin.setPassword(passwordEncoder.encode("Admin@123"));
                admin.setFirstName("Super");
                admin.setLastName("Admin");
                admin.setRole(Role.SUPER_ADMIN);
                admin.setEnabled(true);
                userRepository.save(admin);
            }
        };
    }
}
