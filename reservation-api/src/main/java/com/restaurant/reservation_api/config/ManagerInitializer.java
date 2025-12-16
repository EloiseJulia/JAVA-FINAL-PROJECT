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

/**
 * Initializes manager user accounts for each restaurant on application startup.
 * Creates one manager account per restaurant and links them together.
 * Runs after AdminInitializer (@Order(2)).
 */
@Component
@Order(2) // Run after AdminInitializer
public class ManagerInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ManagerInitializer.class);

    private final UserAccountRepository userAccountRepository;
    private final RoleRepository roleRepository;
    private final RestaurantRepository restaurantRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.security.manager.password:Manager@123}")
    private String managerPassword; // Shared password for all manager accounts

    public ManagerInitializer(UserAccountRepository userAccountRepository, RoleRepository roleRepository,
            RestaurantRepository restaurantRepository, PasswordEncoder passwordEncoder) {
        this.userAccountRepository = userAccountRepository;
        this.roleRepository = roleRepository;
        this.restaurantRepository = restaurantRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Creates manager accounts for each restaurant in the database.
     * Each manager is linked to a specific restaurant and can only manage that restaurant.
     */
    @Override
    @Transactional
    public void run(String... args) {
        Role managerRole = ensureRole(RoleName.MANAGER);

        // Create manager for Restaurant 1 (Java Bistro)
        createManagerIfNotExists("manager1@dumplinghouse.local", managerPassword, 1L, managerRole, "Java Bistro");

        // Create manager for Restaurant 2 (Dragon Noodle House)
        createManagerIfNotExists("manager2@dumplinghouse.local", managerPassword, 2L, managerRole,
                "Dragon Noodle House");

        // Create manager for Restaurant 3 (Golden Dumpling Restaurant)
        createManagerIfNotExists("manager3@dumplinghouse.local", managerPassword, 3L, managerRole,
                "Golden Dumpling Restaurant");
    }

    /**
     * Creates a manager account if it doesn't exist, or updates it if the restaurant link is missing.
     * 
     * @param email Manager email address
     * @param password Plain text password (will be hashed)
     * @param restaurantId ID of the restaurant this manager manages
     * @param managerRole MANAGER role entity
     * @param restaurantName Restaurant name for logging
     */
    private void createManagerIfNotExists(String email, String password, Long restaurantId, Role managerRole,
            String restaurantName) {
        userAccountRepository.findByEmail(email).ifPresentOrElse(
                existing -> {
                    // Update existing account: link to restaurant if not linked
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
                    // Create new manager account linked to restaurant
                    Restaurant restaurant = restaurantRepository.findById(restaurantId)
                            .orElseThrow(() -> new RuntimeException(
                                    "Restaurant not found with id: " + restaurantId + " (" + restaurantName + ")"));
                    UserAccount manager = new UserAccount();
                    manager.setEmail(email);
                    manager.setPassword(passwordEncoder.encode(password)); // Hash password with BCrypt
                    manager.setRoles(Set.of(managerRole)); // Assign MANAGER role
                    manager.setRestaurant(restaurant); // Link to restaurant
                    userAccountRepository.save(manager);
                    log.info("Manager user created: {} for restaurant {}", email, restaurantName);
                });
    }

    /**
     * Ensures a role exists in the database, creates it if missing.
     */
    private Role ensureRole(RoleName roleName) {
        return roleRepository.findByName(roleName).orElseGet(() -> roleRepository.save(new Role(roleName)));
    }
}

