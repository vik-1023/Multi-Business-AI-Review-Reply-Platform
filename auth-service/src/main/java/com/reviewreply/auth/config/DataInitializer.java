package com.reviewreply.auth.config;

import com.reviewreply.auth.entity.User;
import com.reviewreply.auth.repository.UserRepository;
import com.reviewreply.common.enums.Role;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("!test")
public class DataInitializer {

    private static final String DEFAULT_PASSWORD = "Admin@123";

    @Bean
    CommandLineRunner initSeedUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            seedUser(userRepository, passwordEncoder, "superadmin", "admin@reviewreply.com",
                    Role.SUPER_ADMIN, null, "Super", "Admin");
            seedUser(userRepository, passwordEncoder, "bizadmin", "bizadmin@example.com",
                    Role.BUSINESS_ADMIN, 1L, "Business", "Admin");
            seedUser(userRepository, passwordEncoder, "employee1", "employee@example.com",
                    Role.EMPLOYEE, 1L, "John", "Employee");
        };
    }

    private void seedUser(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          String username,
                          String email,
                          Role role,
                          Long businessId,
                          String firstName,
                          String lastName) {
        User user = userRepository.findByUsername(username).orElseGet(User::new);
        if (user.getId() == null) {
            user.setUsername(username);
            user.setEmail(email);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setRole(role);
            user.setBusinessId(businessId);
        }
        user.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
        user.setEnabled(true);
        userRepository.save(user);
    }
}
