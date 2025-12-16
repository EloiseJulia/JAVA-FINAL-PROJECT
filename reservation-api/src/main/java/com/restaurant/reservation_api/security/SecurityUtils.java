package com.restaurant.reservation_api.security;

import com.restaurant.reservation_api.model.RoleName;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

// 安全工具类：从 SecurityContext 获取当前已认证用户的信息（用户ID、客户ID、餐厅ID、角色等）
@Component
public class SecurityUtils {

    // 获取当前已认证的用户主体
    public Optional<UserPrincipal> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal)) {
            return Optional.empty();
        }
        return Optional.of((UserPrincipal) authentication.getPrincipal());
    }

    // 获取当前用户的ID
    public Optional<Long> getCurrentUserId() {
        return getCurrentUser().map(UserPrincipal::getId);
    }

    // 获取当前用户的客户ID（如果用户未关联客户则返回空）
    public Optional<Long> getCurrentCustomerId() {
        return getCurrentUser().map(UserPrincipal::getCustomerId);
    }

    // 获取当前用户的餐厅ID（如果用户不是店长或未关联餐厅则返回空）
    public Optional<Long> getCurrentRestaurantId() {
        return getCurrentUser().map(UserPrincipal::getRestaurantId);
    }

    // 检查当前用户是否有指定角色
    public boolean hasRole(RoleName role) {
        return getCurrentUser()
                .map(user -> user.getRoles().contains(role))
                .orElse(false);
    }
}

