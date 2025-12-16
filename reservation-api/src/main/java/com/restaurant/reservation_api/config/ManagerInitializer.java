package com.restaurant.reservation_api.config;

import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.Role;
import com.restaurant.reservation_api.model.RoleName;
import com.restaurant.reservation_api.model.UserAccount;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RoleRepository;
import com.restaurant.reservation_api.repository.UserAccountRepository;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(2) // Run after AdminInitializer
public class ManagerInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ManagerInitializer.class);

    private final UserAccountRepository userAccountRepository;
    private final RoleRepository roleRepository;
    private final RestaurantRepository restaurantRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.security.manager.password:Manager@123}")
    private String managerPassword;

    public ManagerInitializer(UserAccountRepository userAccountRepository, RoleRepository roleRepository,
            RestaurantRepository restaurantRepository, PasswordEncoder passwordEncoder) {
        this.userAccountRepository = userAccountRepository;
        this.roleRepository = roleRepository;
        this.restaurantRepository = restaurantRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Role managerRole = ensureRole(RoleName.MANAGER);

        // Manager for Restaurant 1 (Java Bistro)
        createManagerIfNotExists("manager1@dumplinghouse.local", managerPassword, 1L, managerRole, "Java Bistro");

        // Manager for Restaurant 2 (Dragon Noodle House)
        createManagerIfNotExists("manager2@dumplinghouse.local", managerPassword, 2L, managerRole,
                "Dragon Noodle House");

        // Manager for Restaurant 3 (Golden Dumpling Restaurant)
        createManagerIfNotExists("manager3@dumplinghouse.local", managerPassword, 3L, managerRole,
                "Golden Dumpling Restaurant");
    }

    private void createManagerIfNotExists(String email, String password, Long restaurantId, Role managerRole,
            String restaurantName) {
        userAccountRepository.findByEmail(email).ifPresentOrElse(
                existing -> {
                    Restaurant restaurant = restaurantRepository.findById(restaurantId).orElse(null);
                    if (restaurant != null && (existing.getRestaurant() == null
                            || !existing.getRestaurant().getId().equals(restaurantId))) {
                        existing.setRestaurant(restaurant);
                        if (!existing.getRoles().contains(managerRole)) {
                            existing.addRole(managerRole);
                        }
                        userAccountRepository.save(existing);
                        log.info("Manager user {} updated for restaurant {}", email, restaurantName);
                    }
                },
                () -> {
                    Restaurant restaurant = restaurantRepository.findById(restaurantId)
                            .orElseThrow(() -> new RuntimeException(
                                    "Restaurant not found with id: " + restaurantId + " (" + restaurantName + ")"));
                    UserAccount manager = new UserAccount();
                    manager.setEmail(email);
                    manager.setPassword(passwordEncoder.encode(password));
                    manager.setRoles(Set.of(managerRole));
                    manager.setRestaurant(restaurant);
                    userAccountRepository.save(manager);
                    log.info("Manager user created: {} for restaurant {}", email, restaurantName);
                });
    }

    private Role ensureRole(RoleName roleName) {
        return roleRepository.findByName(roleName).orElseGet(() -> roleRepository.save(new Role(roleName)));
    }
}

