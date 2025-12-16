package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.LoginRequest;
import com.restaurant.reservation_api.dto.request.RegisterRequest;
import com.restaurant.reservation_api.dto.response.AuthResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Role;
import com.restaurant.reservation_api.model.RoleName;
import com.restaurant.reservation_api.model.UserAccount;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.RoleRepository;
import com.restaurant.reservation_api.repository.UserAccountRepository;
import com.restaurant.reservation_api.security.JwtService;
import com.restaurant.reservation_api.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final RoleRepository roleRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserAccountRepository userAccountRepository, RoleRepository roleRepository,
            CustomerRepository customerRepository, PasswordEncoder passwordEncoder, JwtService jwtService,
            AuthenticationManager authenticationManager) {
        this.userAccountRepository = userAccountRepository;
        this.roleRepository = roleRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    // 注册新用户账户并创建关联的客户资料
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // 检查邮箱是否已被注册
        if (userAccountRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email has already been registered.");
        }

        // 获取默认的 USER 角色
        Role userRole = roleRepository.findByName(RoleName.USER)
                .orElseThrow(() -> new ValidationException("USER role is missing."));

        // 创建用户账户，密码使用 BCrypt 加密
        UserAccount user = new UserAccount();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.addRole(userRole);

        // 创建客户资料
        Customer customer = new Customer();
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());

        // 关联用户和客户（一对一关系）
        user.setCustomer(customer);

        // 保存到数据库（级联保存客户），生成 JWT token 并返回
        UserAccount savedUser = userAccountRepository.save(user);
        return buildAuthResponse(UserPrincipal.fromUser(savedUser));
    }

    // 用户登录验证并生成 JWT token
    public AuthResponse login(LoginRequest request) {
        // 创建认证令牌（包含邮箱和密码）
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                request.getEmail(), request.getPassword());
        
        // 使用 Spring Security 验证用户名和密码（会自动调用 UserDetailsService 和 PasswordEncoder）
        authenticationManager.authenticate(authenticationToken);

        // 验证成功后，从数据库加载用户信息，生成 JWT token 并返回
        UserAccount user = userAccountRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + request.getEmail()));

        return buildAuthResponse(UserPrincipal.fromUser(user));
    }

    // 构建认证响应对象：提取用户信息，生成 JWT token
    private AuthResponse buildAuthResponse(UserPrincipal principal) {
        AuthResponse response = new AuthResponse();
        response.setEmail(principal.getUsername());
        response.setUserId(principal.getId());
        response.setCustomerId(principal.getCustomerId());
        response.setRoles(principal.getRoles());
        // 生成 JWT token（包含用户ID、邮箱、角色等信息）
        response.setAccessToken(jwtService.generateAccessToken(principal));
        response.setExpiresIn(jwtService.getAccessTokenTtlMillis());
        return response;
    }
}

