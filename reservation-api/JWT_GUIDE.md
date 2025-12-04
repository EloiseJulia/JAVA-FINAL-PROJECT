# JWT Authentication Guide

## 🔐 Overview

This application uses JWT (JSON Web Token) for stateless authentication. Users must register and login to receive a token, which is then used to access protected endpoints.

## 📋 Architecture

### Components

1. **JwtTokenProvider** - Generates and validates JWT tokens
2. **JwtAuthenticationFilter** - Intercepts requests and validates tokens
3. **CustomUserDetailsService** - Loads user data from database
4. **AuthController** - Handles registration and login
5. **SecurityConfig** - Configures Spring Security with JWT

### Flow

```
┌─────────────┐
│   Client    │
└──────┬──────┘
       │ 1. POST /api/auth/register
       │    {username, email, password}
       ▼
┌──────────────────┐
│  AuthController  │
│  - Hash password │
│  - Save user     │
└──────┬───────────┘
       │ 2. User created
       ▼
┌─────────────┐
│   Client    │
│  Stores     │
│  credentials│
└──────┬──────┘
       │ 3. POST /api/auth/login
       │    {username, password}
       ▼
┌──────────────────┐
│  AuthController  │
│  - Verify creds  │
│  - Generate JWT  │
└──────┬───────────┘
       │ 4. Return JWT token
       │    {token, username, email, role}
       ▼
┌─────────────┐
│   Client    │
│  Stores JWT │
└──────┬──────┘
       │ 5. Request with JWT
       │    Header: Authorization: Bearer <token>
       ▼
┌──────────────────────┐
│ JwtAuthFilter        │
│ - Extract token      │
│ - Validate signature │
│ - Check expiration   │
└──────┬───────────────┘
       │ 6. Set authentication
       ▼
┌──────────────────┐
│  Protected       │
│  Resource        │
└──────────────────┘
```

## 🚀 Usage

### 1. Register a New User

```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "securePassword123"
}
```

**Response (201 Created):**
```
User registered successfully!
```

### 2. Login

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "john_doe",
  "password": "securePassword123"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "john_doe",
  "email": "john@example.com",
  "role": "USER"
}
```

### 3. Access Protected Endpoints

Include the JWT token in the `Authorization` header:

```http
GET /api/reservations/1
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### 4. Get Current User Info

```http
GET /api/auth/me
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Response:**
```json
{
  "token": null,
  "username": "john_doe",
  "email": "john@example.com",
  "role": "USER"
}
```

## 🔒 Security Configuration

### Public Endpoints (No Authentication Required)

- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login
- `GET /api/restaurants/**` - Browse restaurants
- `/h2-console/**` - H2 Database Console (dev only)
- `/swagger-ui/**` - API Documentation

### Protected Endpoints (Authentication Required)

- `GET /api/auth/me` - Get current user
- `POST /api/reservations` - Create reservation
- `PUT /api/reservations/{id}/cancel` - Cancel reservation
- `POST /api/reviews` - Create review
- All other endpoints not listed as public

## ⚙️ Configuration

### JWT Settings (application.properties)

```properties
# JWT Secret Key (Base64 encoded)
jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970

# JWT Expiration (24 hours in milliseconds)
jwt.expiration=86400000
```

### Token Expiration

- Default: **24 hours** (86400000 ms)
- After expiration, users must login again to get a new token

## 🧪 Testing

Use the provided `jwt-tests.http` file to test all authentication scenarios:

1. User registration
2. Login
3. Accessing protected endpoints
4. Token validation
5. Error cases (wrong password, duplicate username, etc.)

## 🛡️ Security Best Practices

1. **HTTPS Only** - Always use HTTPS in production
2. **Strong Passwords** - Enforce password complexity rules
3. **Token Storage** - Store tokens securely (HttpOnly cookies or secure storage)
4. **Token Refresh** - Implement refresh tokens for better UX
5. **Rate Limiting** - Prevent brute force attacks on login
6. **Logout** - Implement token blacklisting for logout

## 🔧 Troubleshooting

### "401 Unauthorized" Error

**Causes:**
- Missing Authorization header
- Invalid token format
- Expired token
- Invalid signature

**Solution:**
- Ensure header format: `Authorization: Bearer <token>`
- Login again to get a fresh token
- Check token hasn't been modified

### "403 Forbidden" Error

**Causes:**
- Valid token but insufficient permissions
- User role doesn't have access to the endpoint

**Solution:**
- Check user role (USER vs ADMIN)
- Verify endpoint permissions in SecurityConfig

### Token Not Working After Server Restart

**Cause:**
- JWT secret changed (if using random secret)

**Solution:**
- Use a fixed secret in `application.properties`
- Users need to login again after server restart with new secret

## 📚 Additional Resources

- [JWT.io](https://jwt.io/) - JWT Debugger
- [Spring Security Documentation](https://spring.io/projects/spring-security)
- [OWASP JWT Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/JSON_Web_Token_for_Java_Cheat_Sheet.html)

## 🎯 Next Steps

1. ✅ Basic JWT authentication
2. ⏳ Refresh token mechanism
3. ⏳ Role-based access control (RBAC)
4. ⏳ OAuth2 integration
5. ⏳ Two-factor authentication (2FA)
