package com.restaurant.config;

import com.restaurant.model.UserAccount;
import com.restaurant.model.UserRole;
import com.restaurant.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {

    @Bean
    public CommandLineRunner adminSeed(UserAccountRepository userAccountRepository,
                                       PasswordEncoder passwordEncoder) {
        return args -> {
            if (userAccountRepository.findByEmail("admin@example.com").isEmpty()) {
                UserAccount admin = new UserAccount(
                        "admin@example.com",
                        passwordEncoder.encode("admin123"),
                        UserRole.ADMIN,
                        null
                );
                userAccountRepository.save(admin);
            }
        };
    }
}
