package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.LoginRequest;
import com.restaurant.reservation_api.dto.request.RegisterRequest;
import com.restaurant.reservation_api.dto.response.AuthResponse;
import com.restaurant.reservation_api.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 用户认证控制器：处理注册和登录，返回 JWT token（所有端点公开访问）
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // 注册新用户账户并创建关联的客户资料
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return new ResponseEntity<>(authService.register(request), HttpStatus.CREATED);
    }

    // 用户登录：验证邮箱密码，返回 JWT token
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}

