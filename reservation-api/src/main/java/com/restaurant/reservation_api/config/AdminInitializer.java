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

    @Override
    @Transactional
    public void run(String... args) {
        if (!adminEnabled) {
            return;
        }

        Role adminRole = ensureRole(RoleName.ADMIN);
        Role userRole = ensureRole(RoleName.USER);

        userAccountRepository.findByEmail(adminEmail).ifPresentOrElse(
                existing -> {
                    if (!existing.getRoles().contains(adminRole)) {
                        existing.addRole(adminRole);
                        existing.addRole(userRole);
                        userAccountRepository.save(existing);
                        log.info("Admin user roles updated for {}", adminEmail);
                    }
                },
                () -> {
                    UserAccount admin = new UserAccount();
                    admin.setEmail(adminEmail);
                    admin.setPassword(passwordEncoder.encode(adminPassword));
                    admin.setRoles(Set.of(adminRole, userRole));
                    userAccountRepository.save(admin);
                    log.info("Admin user created with email {}", adminEmail);
                });
    }

    private Role ensureRole(RoleName roleName) {
        return roleRepository.findByName(roleName).orElseGet(() -> roleRepository.save(new Role(roleName)));
    }
}

