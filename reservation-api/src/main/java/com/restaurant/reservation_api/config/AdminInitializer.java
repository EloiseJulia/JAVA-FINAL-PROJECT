package com.restaurant.reservation_api.config;

import com.restaurant.reservation_api.model.Role;
import com.restaurant.reservation_api.model.RoleName;
import com.restaurant.reservation_api.model.UserAccount;
import com.restaurant.reservation_api.repository.RoleRepository;
import com.restaurant.reservation_api.repository.UserAccountRepository;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Initializes the default admin user account on application startup.
 * Reads admin credentials from application.properties and creates/updates the admin account.
 */
@Component
public class AdminInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UserAccountRepository userAccountRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.security.admin.enabled:true}")
    private boolean adminEnabled;

    @Value("${app.security.admin.email:admin@example.com}")
    private String adminEmail;

    @Value("${app.security.admin.password:Admin@123}")
    private String adminPassword;

    public AdminInitializer(UserAccountRepository userAccountRepository, RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {
        this.userAccountRepository = userAccountRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Creates or updates the admin user account on startup.
     * If admin is disabled in config, this method returns early.
     */
    @Override
    @Transactional
    public void run(String... args) {
        if (!adminEnabled) {
            return;
        }

        Role adminRole = ensureRole(RoleName.ADMIN);
        Role userRole = ensureRole(RoleName.USER);

        // Check if admin account exists, update roles if needed, or create new account
        userAccountRepository.findByEmail(adminEmail).ifPresentOrElse(
                existing -> {
                    // Update existing account: add ADMIN role if missing
                    if (!existing.getRoles().contains(adminRole)) {
                        existing.addRole(adminRole);
                        existing.addRole(userRole);
                        userAccountRepository.save(existing);
                        log.info("Admin user roles updated for {}", adminEmail);
                    }
                },
                () -> {
                    // Create new admin account
                    UserAccount admin = new UserAccount();
                    admin.setEmail(adminEmail);
                    admin.setPassword(passwordEncoder.encode(adminPassword)); // Hash password with BCrypt
                    admin.setRoles(Set.of(adminRole, userRole)); // Assign ADMIN and USER roles
                    userAccountRepository.save(admin);
                    log.info("Admin user created with email {}", adminEmail);
                });
    }

    /**
     * Ensures a role exists in the database, creates it if missing.
     */
    private Role ensureRole(RoleName roleName) {
        return roleRepository.findByName(roleName).orElseGet(() -> roleRepository.save(new Role(roleName)));
    }
}

