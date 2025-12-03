package com.restaurant.security;

import com.restaurant.entity.UserAccount;
import com.restaurant.enums.UserRole;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class UserAccountDetails implements UserDetails {

    private final Long userId;
    private final Long customerId;
    private final String username;
    private final String password;
    private final UserRole role;

    private UserAccountDetails(
            Long userId,
            Long customerId,
            String username,
            String password,
            UserRole role
    ) {
        this.userId = userId;
        this.customerId = customerId;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public static UserAccountDetails from(UserAccount account) {
        Long linkedCustomer = account.getCustomer() != null ? account.getCustomer().getId() : null;
        return new UserAccountDetails(
                account.getId(),
                linkedCustomer,
                account.getUsername(),
                account.getPasswordHash(),
                account.getRole()
        );
    }

    public Long getUserId() {
        return userId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}




