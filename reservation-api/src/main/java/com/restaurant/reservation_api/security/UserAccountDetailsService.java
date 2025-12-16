package com.restaurant.reservation_api.security;

import com.restaurant.reservation_api.model.UserAccount;
import com.restaurant.reservation_api.repository.UserAccountRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Service that loads user details for Spring Security authentication.
 * Implements UserDetailsService to load user information from database by email (username).
 * Used by JwtAuthenticationFilter to load user details when validating JWT tokens.
 */
@Service
public class UserAccountDetailsService implements UserDetailsService {

    private final UserAccountRepository userAccountRepository;

    public UserAccountDetailsService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    /**
     * Load user by email (username) from database and convert to UserPrincipal.
     * 
     * @param username User email address
     * @return UserPrincipal containing user security information
     * @throws UsernameNotFoundException if user not found
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAccount user = userAccountRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));
        return UserPrincipal.fromUser(user);
    }
}

