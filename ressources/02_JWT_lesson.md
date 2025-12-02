# J10 Lecture - Part 2: Spring Security & JWT Implementation

**Course:** Java Programming (OOP)  
**Instructor:** Baptiste Dupuis  
**Part:** 2 of 2

---

## 🎯 Learning Objectives (Part 2)

By the end of this session, you will understand:

1. Spring Security architecture and components
2. How to encrypt passwords with BCrypt
3. The role of each component (Filter, Service, Util)
4. How to implement JWT authentication step-by-step
5. How to test your secured API

**Prerequisites:** You should have completed Part 1 and understand JWT concepts!

---

## 🏗️ Part 1: The Big Picture (5 minutes)

### Complete Spring Security + JWT Architecture

Before we dive into code, let's understand how all pieces fit together:

```
┌─────────────────────────────────────────────────────────────┐
│                   SPRING SECURITY + JWT                     │
│                    COMPLETE FLOW                            │
└─────────────────────────────────────────────────────────────┘

REGISTRATION:
┌──────────┐         ┌────────────────┐        ┌──────────┐
│  Client  │────────→│ AuthController │───────→│ Database │
└──────────┘         └────────────────┘        └──────────┘
                            ↓
                     Encrypt password
                     with BCrypt


LOGIN:
┌──────────┐         ┌────────────────┐        ┌──────────┐
│  Client  │────────→│ AuthController │        │ Database │
└──────────┘         └───────┬────────┘        └────┬─────┘
     ↑                       │                      │
     │                       ↓                      ↓
     │              Spring Security         Verify credentials
     │              authenticates                   │
     │                       │                      │
     │                       ↓                      │
     │                   JwtUtil ←──────────────────┘
     │              creates JWT token
     │                       │
     └───────────────────────┘
           Return token


AUTHENTICATED REQUEST:
┌──────────┐         ┌─────────────┐       ┌────────────┐
│  Client  │────────→│  JWT Filter │──────→│ Controller │
│ + Token  │         │  (validate) │       │ (process)  │
└──────────┘         └─────────────┘       └────────────┘
                            ↓
                       1. Extract token
                       2. Verify signature
                       3. Check expiration
                       4. Load user
                       5. Set authentication
```

### Key Components We'll Build

| Component              | Purpose                  | Analogy                    |
| ---------------------- | ------------------------ | -------------------------- |
| **User Entity**        | Stores user data         | Your ID card info          |
| **UserRepository**     | Database access          | Filing cabinet             |
| **PasswordEncoder**    | Encrypts passwords       | Lock on your door          |
| **JwtUtil**            | Create/validate tokens   | Ticket printer/scanner     |
| **JWT Filter**         | Intercepts requests      | Security checkpoint        |
| **UserDetailsService** | Loads user info          | Security guard checking ID |
| **AuthController**     | Login/register endpoints | Reception desk             |
| **SecurityConfig**     | Configure protection     | Building security rules    |

---

## 🔐 Part 2: Password Security with BCrypt (5 minutes)

### Why Never Store Plain Passwords?

```
❌ BAD - Plain Text Passwords:
┌──────────────────────────┐
│ User Table               │
├──────────────────────────┤
│ username: zhangwei       │
│ password: MyPass123!     │  ← Anyone who sees database knows password!
└──────────────────────────┘

If database is hacked: Game over! 💀
All passwords exposed!


✅ GOOD - Encrypted Passwords:
┌──────────────────────────────────────────┐
│ User Table                               │
├──────────────────────────────────────────┤
│ username: zhangwei                       │
│ password: $2a$10$N9qo8uLOickgx2Z...     │  ← Encrypted! Safe!
└──────────────────────────────────────────┘

If database is hacked: Passwords are useless! ✅
Hacker sees only encrypted strings!
```

### BCrypt - The Password Guardian

**What is BCrypt?**

- A cryptographic algorithm that encrypts passwords
- One-way encryption (cannot be decrypted!)
- Adds "salt" to make each encryption unique

**How it works:**

```
Password: MyPass123!
         ↓
    [BCrypt Magic]
         ↓
Result: $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy

Key points:
- Same password encrypted twice = different results!
- Impossible to reverse (get password from hash)
- Can only verify: "Does this password match this hash?"
```

### BCrypt in Action

```java
// Create password encoder
PasswordEncoder encoder = new BCryptPasswordEncoder();

// REGISTRATION - Encrypt password before saving
String plainPassword = "MyPass123!";
String encrypted = encoder.encode(plainPassword);
// Result: $2a$10$N9qo8uLOickgx...

// Save encrypted password to database
user.setPassword(encrypted);
userRepository.save(user);


// LOGIN - Verify password
String userEnteredPassword = "MyPass123!";
String storedPassword = user.getPassword(); // $2a$10$N9qo8uLOickgx...

boolean matches = encoder.matches(userEnteredPassword, storedPassword);
// Result: true ✅

// If user enters wrong password
String wrongPassword = "WrongPass!";
boolean matches = encoder.matches(wrongPassword, storedPassword);
// Result: false ❌
```

**Important:** Even if two users have the same password, the encrypted versions will be different!

---

## 🧩 Part 3: Spring Security Components (10 minutes)

### Component 1: UserDetailsService

**Purpose:** Load user information from database

**Real-life analogy:** Like a security guard who checks their computer to verify your ID

```
When someone tries to login:
┌──────────────────────────────────────┐
│  Spring Security says:               │
│  "Who is zhangwei?"                  │
└──────────────────────────────────────┘
         ↓
┌──────────────────────────────────────┐
│  UserDetailsService looks up:       │
│  - Find user in database             │
│  - Get username, password, roles     │
│  - Return UserDetails object         │
└──────────────────────────────────────┘
```

**Simplified concept:**

```java
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Override
    public UserDetails loadUserByUsername(String username) {
        // 1. Find user in database
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }

        // 2. Convert to Spring Security format
        return org.springframework.security.core.userdetails.User
            .withUsername(user.getUsername())
            .password(user.getPassword()) // Already encrypted!
            .authorities(user.getRole())  // USER or ADMIN
            .build();
    }
}
```

---

### Component 2: JwtUtil

**Purpose:** Create and validate JWT tokens

**Real-life analogy:** Like a ticket printer (creates tickets) and scanner (validates tickets)

```
┌─────────────────────────────────────┐
│  JwtUtil - Main Responsibilities:  │
├─────────────────────────────────────┤
│  1. Generate token                  │
│     Input: username                 │
│     Output: JWT token string        │
│                                     │
│  2. Validate token                  │
│     Input: token + user             │
│     Output: true/false              │
│                                     │
│  3. Extract username                │
│     Input: token                    │
│     Output: username string         │
│                                     │
│  4. Check expiration                │
│     Input: token                    │
│     Output: true/false              │
└─────────────────────────────────────┘
```

**Simplified concept:**

```java
@Component
public class JwtUtil {

    private String SECRET_KEY = "mySecretKey123"; // In production: use env variable!
    private long EXPIRATION = 24 * 60 * 60 * 1000; // 24 hours in milliseconds

    // Method 1: Create JWT token
    public String generateToken(String username) {
        return Jwts.builder()
            .setSubject(username)           // Who is this token for?
            .setIssuedAt(new Date())        // When was it created?
            .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
            .signWith(getSigningKey())      // Sign with secret key
            .compact();                     // Build the token string
    }

    // Method 2: Extract username from token
    public String extractUsername(String token) {
        Claims claims = extractAllClaims(token);
        return claims.getSubject();
    }

    // Method 3: Validate token
    public boolean validateToken(String token, UserDetails userDetails) {
        String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    // Method 4: Check if expired
    private boolean isTokenExpired(String token) {
        Date expiration = extractAllClaims(token).getExpiration();
        return expiration.before(new Date());
    }

    // Helper: Extract all data from token
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(getSigningKey())
            .build()
            .parseClaimsJws(token)
            .getBody();
    }

    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
```

**Key takeaways:**

- `generateToken()` → Create new JWT when user logs in
- `validateToken()` → Check if JWT is valid and not expired
- `extractUsername()` → Get username from JWT
- Secret key must be kept safe!

---

### Component 3: JWT Authentication Filter

**Purpose:** Intercept EVERY request and validate JWT

**Real-life analogy:** Like a security checkpoint at the airport - everyone must pass through!

```
Every request goes through this flow:
┌─────────────────────────────────────────┐
│  1. Request arrives                     │
│     GET /api/movies                     │
│     Header: Authorization: Bearer xxx   │
└─────────────────────────────────────────┘
         ↓
┌─────────────────────────────────────────┐
│  2. JWT Filter intercepts               │
│     - Is there a token?                 │
│     - Is it valid?                      │
│     - Is it expired?                    │
└─────────────────────────────────────────┘
         ↓
         YES ✅
         ↓
┌─────────────────────────────────────────┐
│  3. Set authentication                  │
│     Tell Spring Security: "This is      │
│     zhangwei with USER role"            │
└─────────────────────────────────────────┘
         ↓
┌─────────────────────────────────────────┐
│  4. Continue to Controller              │
│     Controller can now process request  │
└─────────────────────────────────────────┘
```

**Simplified concept:**

```java
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                   HttpServletResponse response,
                                   FilterChain filterChain) {

        // Step 1: Extract token from header
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response); // No token, continue
            return;
        }

        String token = authHeader.substring(7); // Remove "Bearer " prefix
        String username = jwtUtil.extractUsername(token);

        // Step 2: Validate token and set authentication
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (jwtUtil.validateToken(token, userDetails)) {
                // Token is valid! Set authentication
                UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                    );

                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // Step 3: Continue to controller
        filterChain.doFilter(request, response);
    }
}
```

**Key takeaways:**

- Runs on EVERY request (even /api/movies, /api/ratings, etc.)
- Extracts JWT from "Authorization: Bearer xxx" header
- Validates token and sets authentication
- If no token or invalid → request continues but user is not authenticated

---

### Component 4: Security Configuration

**Purpose:** Configure which endpoints need authentication

**Real-life analogy:** Building security rules - "Lobby is public, offices need ID card"

```
┌────────────────────────────────────────────┐
│  Security Rules:                           │
├────────────────────────────────────────────┤
│  Public (no auth needed):                  │
│  - POST /api/auth/register  ✅             │
│  - POST /api/auth/login     ✅             │
│                                            │
│  Protected (auth required):                │
│  - GET  /api/movies         🔒             │
│  - POST /api/ratings        🔒             │
│  - ALL other endpoints      🔒             │
│                                            │
│  Admin only:                               │
│  - DELETE /api/movies/*     👑             │
└────────────────────────────────────────────┘
```

**Simplified concept:**

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable() // Disable CSRF for REST API
            .authorizeHttpRequests(auth -> auth
                // Public endpoints - anyone can access
                .requestMatchers("/api/auth/**").permitAll()

                // Admin endpoints - only ADMIN role
                .requestMatchers("/api/admin/**").hasRole("ADMIN")

                // All other endpoints - must be authenticated
                .anyRequest().authenticated()
            )
            .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS) // No sessions!
            .and()
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

**Key takeaways:**

- `/api/auth/**` → Public (login, register)
- Everything else → Must be authenticated
- No sessions! (STATELESS)
- JWT Filter runs before Spring Security's default filter

---

### 💭 Quick Check - Part 1

Think about these questions:

1. **What does UserDetailsService do?**

   - Hint: It loads \_\_\_ from the database

2. **What are the 4 main methods in JwtUtil?**

   - generate**_, validate_**, extract**_, check_**

3. **When does the JWT Filter run?**
   - On every request? Only on protected endpoints? Only on login?

---

## 🚀 Part 4: Building Authentication Endpoints (10 minutes)

### Endpoint 1: Register (Create Account)

```
POST /api/auth/register
{
    "username": "zhangwei",
    "password": "MyPass123!",
    "email": "zhangwei@example.com"
}

Response 200 OK:
{
    "message": "User registered successfully"
}
```

**What happens:**

```java
@PostMapping("/register")
public ResponseEntity<?> register(@RequestBody RegisterRequest request) {

    // Step 1: Check if username already exists
    if (userRepository.existsByUsername(request.getUsername())) {
        return ResponseEntity.badRequest()
            .body("Username already taken");
    }

    // Step 2: Create new user
    User user = new User();
    user.setUsername(request.getUsername());
    user.setEmail(request.getEmail());

    // Step 3: Encrypt password with BCrypt
    String encryptedPassword = passwordEncoder.encode(request.getPassword());
    user.setPassword(encryptedPassword);

    // Step 4: Set default role
    user.setRole("USER");

    // Step 5: Save to database
    userRepository.save(user);

    return ResponseEntity.ok("User registered successfully");
}
```

**Flow diagram:**

```
Client sends:               Server processes:
username + password    →    1. Check username available?
                           2. Create User object
                           3. Encrypt password (BCrypt)
                           4. Set role = USER
                           5. Save to database
                     ←     Success message
```

---

### Endpoint 2: Login (Get JWT Token)

```
POST /api/auth/login
{
    "username": "zhangwei",
    "password": "MyPass123!"
}

Response 200 OK:
{
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "type": "Bearer",
    "username": "zhangwei",
    "role": "USER"
}
```

**What happens:**

```java
@PostMapping("/login")
public ResponseEntity<?> login(@RequestBody LoginRequest request) {

    // Step 1: Authenticate with Spring Security
    authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(
            request.getUsername(),
            request.getPassword()
        )
    );
    // If wrong password → Exception thrown → 401 Unauthorized

    // Step 2: Load user details
    UserDetails userDetails = userDetailsService
        .loadUserByUsername(request.getUsername());

    // Step 3: Generate JWT token
    String token = jwtUtil.generateToken(userDetails.getUsername());

    // Step 4: Return token to client
    return ResponseEntity.ok(new LoginResponse(
        token,
        "Bearer",
        userDetails.getUsername(),
        userDetails.getAuthorities().toString()
    ));
}
```

**Flow diagram:**

```
Client sends:               Server processes:
username + password    →    1. Verify credentials (Spring Security)
                           2. If valid: Load user details
                           3. Generate JWT token
                           4. Return token
                     ←     token + user info

Client stores token:
localStorage.setItem('token', 'eyJhbGci...')
```

---

### Using the Token in Requests

After login, client must include token in EVERY request:

```
GET /api/movies
Headers:
    Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**How to add in different tools:**

```javascript
// In JavaScript (fetch)
fetch('/api/movies', {
    headers: {
        'Authorization': 'Bearer ' + token
    }
})

// In Postman:
// Go to "Authorization" tab
// Select "Bearer Token"
// Paste your token

// In cURL:
curl -H "Authorization: Bearer YOUR_TOKEN_HERE" \
     http://localhost:8080/api/movies
```

---

## 🛡️ Part 5: Protecting Your Endpoints (10 minutes)

### Method 1: Configure in SecurityConfig (Already Done!)

```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/api/auth/**").permitAll()    // Public
    .anyRequest().authenticated()                   // Protected
)
```

This protects ALL endpoints except `/api/auth/**`

---

### Method 2: Use @PreAuthorize Annotation

For role-based protection:

```java
@RestController
@RequestMapping("/api/movies")
public class MovieController {

    // Anyone authenticated can access
    @GetMapping
    public List<MovieResponse> getAllMovies() {
        return movieService.getAllMovies();
    }

    // Only ADMIN can access
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteMovie(@PathVariable Long id) {
        movieService.deleteMovie(id);
        return ResponseEntity.ok("Movie deleted");
    }

    // Only the owner can access
    @DeleteMapping("/ratings/{id}")
    @PreAuthorize("@ratingService.isOwner(#id, authentication.name)")
    public ResponseEntity<?> deleteRating(@PathVariable Long id) {
        ratingService.deleteRating(id);
        return ResponseEntity.ok("Rating deleted");
    }
}
```

---

### Getting Current User in Controller

Sometimes you need to know WHO is making the request:

```java
@PostMapping("/ratings")
public ResponseEntity<?> addRating(@RequestBody AddRatingRequest request,
                                  @AuthenticationPrincipal UserDetails userDetails) {

    // Get current username
    String username = userDetails.getUsername();

    // Use it in your logic
    Rating rating = ratingService.addRating(request, username);

    return ResponseEntity.ok(rating);
}
```

Or use Spring Security context:

```java
@GetMapping("/me")
public ResponseEntity<?> getCurrentUser() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    String username = auth.getName();
    String role = auth.getAuthorities().toString();

    return ResponseEntity.ok(new UserInfo(username, role));
}
```

---

## 🧪 Part 6: Testing Your Secured API (5 minutes)

### Test Flow with Postman

```
Step 1: Register a new user
POST http://localhost:8080/api/auth/register
Body (JSON):
{
    "username": "testuser",
    "password": "Test123!",
    "email": "test@example.com"
}

Expected: 200 OK
"User registered successfully"


Step 2: Login to get token
POST http://localhost:8080/api/auth/login
Body (JSON):
{
    "username": "testuser",
    "password": "Test123!"
}

Expected: 200 OK
{
    "token": "eyJhbGci...",
    "username": "testuser",
    "role": "USER"
}

⚠️ COPY THE TOKEN! You'll need it for next steps.


Step 3: Try accessing protected endpoint WITHOUT token
GET http://localhost:8080/api/movies
(No Authorization header)

Expected: 401 Unauthorized or 403 Forbidden


Step 4: Access protected endpoint WITH token
GET http://localhost:8080/api/movies
Headers:
    Authorization: Bearer eyJhbGci...

Expected: 200 OK
[... list of movies ...]


Step 5: Try accessing admin endpoint with USER role
DELETE http://localhost:8080/api/movies/1
Headers:
    Authorization: Bearer eyJhbGci...

Expected: 403 Forbidden
"Access Denied"
```

---

### Testing Scenarios Checklist

```
✅ Test 1: Register new user
   → Should succeed

✅ Test 2: Register with existing username
   → Should fail (400 Bad Request)

✅ Test 3: Login with correct credentials
   → Should return token

✅ Test 4: Login with wrong password
   → Should fail (401 Unauthorized)

✅ Test 5: Access protected endpoint without token
   → Should fail (401 Unauthorized)

✅ Test 6: Access protected endpoint with valid token
   → Should succeed

✅ Test 7: Access protected endpoint with expired token
   → Should fail (401 Unauthorized)

✅ Test 8: Access admin endpoint with USER role
   → Should fail (403 Forbidden)

✅ Test 9: Use token after 24 hours
   → Should fail (token expired)
```

---

## 🔒 Part 7: Security Best Practices (5 minutes)

### ✅ DO These Things

```
1. Password Security
   ✅ Use BCrypt (never plain text!)
   ✅ Enforce password requirements:
      - Minimum 8 characters
      - Mix of letters, numbers, symbols
   ✅ Never log passwords

2. JWT Security
   ✅ Use strong secret key (at least 256 bits)
   ✅ Store secret in environment variables, not code
   ✅ Set reasonable expiration (15 min - 24 hours)
   ✅ Use HTTPS in production (never HTTP!)
   ✅ Validate tokens on every request

3. API Security
   ✅ Use HTTPS everywhere in production
   ✅ Implement rate limiting (prevent brute force)
   ✅ Validate all input data
   ✅ Return generic error messages (don't expose details)
   ✅ Log authentication attempts

4. Token Storage (Client-side)
   ✅ Best: httpOnly cookies with CSRF protection
   ⚠️  OK: In-memory storage
   ❌ Avoid: localStorage (vulnerable to XSS)
```

---

### ❌ DON'T Do These Things

```
1. Passwords
   ❌ Store plain text passwords
   ❌ Use weak hashing (MD5, SHA1)
   ❌ Send passwords in URLs
   ❌ Log passwords anywhere

2. JWT
   ❌ Put sensitive data in payload (passwords, credit cards)
   ❌ Use weak secret keys
   ❌ Hardcode secrets in source code
   ❌ Send tokens over HTTP (must use HTTPS!)
   ❌ Set very long expiration times (> 1 week)

3. API
   ❌ Expose detailed error messages
   ❌ Allow unlimited login attempts
   ❌ Trust only client-side validation
   ❌ Skip input validation
```

---

### Production Checklist

```
Before deploying to production:

□ Secret key is in environment variable
□ HTTPS is enabled (no HTTP!)
□ Password requirements enforced
□ Rate limiting implemented
□ Error messages are generic
□ Logging is configured
□ Token expiration is reasonable
□ CORS is properly configured
□ Database credentials are secure
□ No sensitive data in JWT payload
```

---

## 📝 Part 8: Summary & Key Takeaways (5 minutes)

### The Complete Flow - One More Time

```
1. REGISTRATION
   User → Controller → Encrypt password → Save to DB

2. LOGIN
   User → Controller → Verify credentials → Generate JWT → Return token

3. AUTHENTICATED REQUEST
   User + Token → JWT Filter → Validate → Set auth → Controller

4. AUTHORIZATION
   Controller → Check role → Allow/Deny based on permissions
```

---

### Key Components Summary

| Component              | Purpose                  | Analogy                     |
| ---------------------- | ------------------------ | --------------------------- |
| **BCrypt**             | Encrypt passwords        | Lock on safe                |
| **UserDetailsService** | Load user from DB        | Security guard checking ID  |
| **JwtUtil**            | Create/validate tokens   | Ticket printer/scanner      |
| **JWT Filter**         | Validate every request   | Airport security checkpoint |
| **SecurityConfig**     | Define security rules    | Building security policy    |
| **AuthController**     | Login/register endpoints | Reception desk              |

---

### Important Code Patterns to Remember

```java
// 1. Encrypt password
String encrypted = passwordEncoder.encode(plainPassword);

// 2. Generate token
String token = jwtUtil.generateToken(username);

// 3. Validate token
boolean valid = jwtUtil.validateToken(token, userDetails);

// 4. Extract username
String username = jwtUtil.extractUsername(token);

// 5. Get current user
Authentication auth = SecurityContextHolder.getContext().getAuthentication();
String username = auth.getName();

// 6. Protect endpoint
@PreAuthorize("hasRole('ADMIN')")
public void adminOnlyMethod() { }
```

---

## 🎯 Next Steps - Lab Practice

In the lab, you will:

1. ✅ Add User entity and UserRepository to your Movie API
2. ✅ Implement BCrypt password encryption
3. ✅ Create JwtUtil class
4. ✅ Create JWT Filter
5. ✅ Configure Spring Security
6. ✅ Add register and login endpoints
7. ✅ Protect your existing endpoints
8. ✅ Test everything with Postman

**Prepare for the lab:**

- Make sure Lab 9 (Movie Rating API) is working
- Review Part 1 (JWT concepts)
- Install Postman
- Be ready to code! 💻

---

## ❓ Common Questions

**Q: Where should I store the JWT secret key?**  
A: In production: environment variables. In development: application.properties (but NEVER commit it to Git!)

**Q: How long should tokens be valid?**  
A: Typically 15 minutes to 24 hours. Shorter = more secure, longer = better UX.

**Q: What if I want to logout?**  
A: Client simply deletes the token. For server-side logout, you need a token blacklist (advanced topic).

**Q: Can I refresh expired tokens?**  
A: Yes! Use refresh tokens (advanced topic we'll cover later).

**Q: What's the difference between 401 and 403?**  
A: 401 = Not authenticated (no valid token). 403 = Authenticated but not authorized (wrong role).

---

## 📚 Additional Resources

- **Spring Security Docs:** https://spring.io/projects/spring-security
- **JWT.io:** https://jwt.io/ (decode and test JWTs)
- **JJWT Library:** https://github.com/jwtk/jjwt
- **BCrypt Calculator:** https://bcrypt-generator.com/
- **OWASP Top 10:** https://owasp.org/www-project-top-ten/

---

## 🎓 Final Review Questions

Before starting the lab, make sure you can answer:

1. What are the 3 parts of a JWT?
2. Why do we use BCrypt?
3. What does the JWT Filter do?
4. When is the JWT token created?
5. How does the client send the token to the server?
6. What's the difference between authentication and authorization?
7. How do you protect an endpoint for ADMIN only?

If you can answer these, you're ready for the lab! 🚀

---

**See you in the lab! Good luck! 🎯**
