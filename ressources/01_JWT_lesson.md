# J10 Lecture - Part 1: Security Concepts & JWT Basics

**Course:** Java Programming (OOP)  
**Instructor:** Baptiste Dupuis  
**Part:** 1 of 2

---

## 🎯 Learning Objectives (Part 1)

By the end of this session, you will understand:

1. What authentication and authorization mean
2. The difference between sessions and JWT
3. How JWT tokens work
4. JWT structure (Header, Payload, Signature)
5. Complete JWT workflow from login to request

---

## 📚 Part 1: Understanding Security Concepts (15 minutes)

### What is Authentication?

**Authentication** = Proving who you are (身份验证)

#### Real-Life Example: Going to the Cinema 🎬

```
Step 1: You arrive at the cinema
Step 2: Staff asks: "Who are you?"
Step 3: You show your ID card
Step 4: Staff checks: "Yes, you are Zhang Wei"
Step 5: ✅ You are authenticated (your identity is confirmed)
```

#### In Web Applications:

**Example: Logging into WeChat (微信)**

```
┌─────────────────────────────────────┐
│  WECHAT LOGIN PAGE                  │
├─────────────────────────────────────┤
│  Phone: +86 138 0000 0000           │
│  Password: ●●●●●●●●                 │
│                                     │
│          [  LOGIN  ]                │
└─────────────────────────────────────┘
         ↓
    You click LOGIN
         ↓
┌─────────────────────────────────────┐
│  WeChat checks:                     │
│  ✓ Does this phone number exist?    │
│  ✓ Is the password correct?         │
└─────────────────────────────────────┘
         ↓
    If YES ✅
         ↓
┌─────────────────────────────────────┐
│  Welcome Zhang Wei!                 │
│  You are now logged in              │
└─────────────────────────────────────┘
```

**Simple rule:** Authentication answers the question: **"Who are you?"** (你是谁？)

---

### What is Authorization?

**Authorization** = What you are allowed to do (权限验证)

#### Real-Life Example: Cinema Continued 🎬

```
You are authenticated (they know you're Zhang Wei) ✅

Now, what can you do?

Your ticket says: "Seat A12, Movie: Wandering Earth 2"

✅ You CAN enter theater 3 (your movie)
❌ You CANNOT enter theater 1 (different movie)
❌ You CANNOT sit in seat B15 (not your seat)
✅ You CAN use the bathroom (public area)
```

**Even though the cinema knows WHO you are (authentication), your ticket controls WHAT you can do (authorization).**

#### In Web Applications:

**Example: Bilibili (哔哩哔哩)**

After you login (authenticated), different users can do different things:

```
┌──────────────────────────────────────────────────┐
│  REGULAR USER (普通用户)                          │
├──────────────────────────────────────────────────┤
│  ✅ Watch videos                                 │
│  ✅ Like videos (点赞)                           │
│  ✅ Comment on videos (评论)                     │
│  ✅ Follow creators (关注)                       │
│  ❌ Delete other people's videos                 │
│  ❌ Ban users                                    │
└──────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────┐
│  UP MASTER (UP主 - Content Creator)              │
├──────────────────────────────────────────────────┤
│  ✅ Watch videos                                 │
│  ✅ Like videos                                  │
│  ✅ Comment on videos                            │
│  ✅ Upload videos (上传视频)                     │
│  ✅ Delete THEIR OWN videos                      │
│  ✅ Manage THEIR OWN channel                     │
│  ❌ Delete other people's videos                 │
│  ❌ Ban users                                    │
└──────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────┐
│  BILIBILI ADMIN (管理员)                          │
├──────────────────────────────────────────────────┤
│  ✅ Watch videos                                 │
│  ✅ Like videos                                  │
│  ✅ Comment on videos                            │
│  ✅ Delete ANY video                             │
│  ✅ Ban ANY user (封禁用户)                      │
│  ✅ Access admin panel (管理后台)                │
└──────────────────────────────────────────────────┘
```

**Simple rule:** Authorization answers the question: **"What are you allowed to do?"** (你能做什么？)

---

### Authentication + Authorization Together

#### Complete Example: Taobao Shopping (淘宝购物) 🛒

**Scenario:** Li Ming wants to cancel someone else's order

```
Step 1: Authentication (Who are you?)
┌────────────────────────────────┐
│  Li Ming enters:               │
│  Phone: +86 139 0000 1234      │
│  Password: myTaobaoPass123     │
└────────────────────────────────┘
         ↓
    System checks credentials
         ↓
    ✅ Correct! Li Ming is authenticated


Step 2: Authorization (What can you do?)
┌────────────────────────────────┐
│  Li Ming tries to cancel       │
│  order #88888888 (not his!)    │
└────────────────────────────────┘
         ↓
    System checks order ownership
         ↓
    Order belongs to: Wang Fang (not Li Ming!)
         ↓
    ❌ DENIED! You can only cancel YOUR OWN orders


Result: "抱歉，您只能取消自己的订单"
        (Sorry, you can only cancel your own orders)
```

**Now with Li Ming's own order:**

```
Step 1: Authentication (Who are you?)
┌────────────────────────────────┐
│  Li Ming enters:               │
│  Phone: +86 139 0000 1234      │
│  Password: myTaobaoPass123     │
└────────────────────────────────┘
         ↓
    System checks credentials
         ↓
    ✅ Correct! Li Ming is authenticated


Step 2: Authorization (What can you do?)
┌────────────────────────────────┐
│  Li Ming tries to cancel       │
│  order #99999999 (his order!)  │
└────────────────────────────────┘
         ↓
    System checks order ownership
         ↓
    Order belongs to: Li Ming ✅
         ↓
    ✅ ALLOWED! This is your order


Result: "订单已取消" (Order cancelled successfully!)
```

---

### More Real Examples in China

#### Example 1: Alipay (支付宝) Payment

```
Authentication:
- You scan QR code at restaurant
- Alipay asks for face recognition OR password
- ✅ Verified! You are Li Ming

Authorization:
- System checks: Does Li Ming have enough money?
- Balance: ¥500, Cost: ¥50
- ✅ Authorized! Payment approved
```

#### Example 2: WeChat Moments (朋友圈)

```
Authentication:
- You open WeChat app
- You are logged in as Zhang Wei ✅

Authorization:
- You try to see Wang Fang's moments
- Wang Fang's privacy: "Friends only"
- Check: Is Zhang Wei a friend of Wang Fang?
  - If YES ✅ → You can see the moments
  - If NO ❌ → You see: "仅朋友可见" (Friends only)
```

#### Example 3: Didi (滴滴) Ride Sharing

```
Authentication:
- You open Didi app
- Login with phone number ✅

Authorization - Regular User:
- ✅ CAN request a ride (叫车)
- ✅ CAN see ride history
- ❌ CANNOT accept ride requests (you're not a driver!)

Authorization - Didi Driver (司机):
- ✅ CAN request rides (as passenger)
- ✅ CAN accept ride requests (as driver)
- ✅ CAN see driver dashboard
```

---

### Summary Table

| Question             | Process        | Example in China                           |
| -------------------- | -------------- | ------------------------------------------ |
| **Who are you?**     | Authentication | Login to WeChat with phone + password      |
| **What can you do?** | Authorization  | Check if you can cancel an order on Taobao |

**Remember:**

- 🔐 **Authentication** = Login (prove identity) - 身份验证
- 🔑 **Authorization** = Permissions (what you can access) - 权限验证

---

### 💭 Quick Check - Part 1

Think about these questions (discuss with your neighbor for 2 minutes):

1. **Scenario:** You login to Bilibili successfully, but can't upload videos. Is this an authentication problem or authorization problem?

2. **Scenario:** You enter wrong password on WeChat. Is this an authentication problem or authorization problem?

3. **Real life:** At the cinema, you show your ID (authentication) and then your ticket (authorization). Can you think of another real-life example where you need both?

---

## 🔄 Part 2: Traditional vs Modern Authentication (5 minutes)

### Traditional Authentication (Session-based)

```
Step 1: User logs in
┌──────────┐                    ┌──────────┐
│  Client  │─── Username+Pwd ──→│  Server  │
└──────────┘                    └──────────┘
                                      ↓
                                 Verify credentials
                                      ↓
                                 Create session in memory
                                 Session ID: "abc123"
                                      ↓
┌──────────┐                    ┌──────────┐
│  Client  │←── Session Cookie ─│  Server  │
│          │    (abc123)        │          │
└──────────┘                    └──────────┘


Step 2: User makes request
┌──────────┐                    ┌──────────┐
│  Client  │─── Cookie: abc123 ─│  Server  │
└──────────┘                    └──────────┘
                                      ↓
                                 Look up session "abc123"
                                 in memory/database
                                      ↓
                                 Find user: Zhang Wei
                                      ↓
                                 Process request
```

**How it works:**

- Server creates a session and stores it in memory or database
- Client gets a session ID cookie
- Server must remember all active sessions

**Problems with sessions:**

- ❌ Server must store all sessions (memory intensive)
- ❌ Difficult to scale across multiple servers
- ❌ Session data lost if server restarts
- ❌ Not ideal for mobile apps

---

### Modern Authentication (JWT Token-based)

```
Step 1: User logs in
┌──────────┐                    ┌──────────┐
│  Client  │─── Username+Pwd ──→│  Server  │
└──────────┘                    └──────────┘
                                      ↓
                                 Verify credentials
                                      ↓
                                 Create JWT token
                                 (contains user info)
                                      ↓
┌──────────┐                    ┌──────────┐
│  Client  │←────── JWT ────────│  Server  │
│          │    eyJhbGci...     │          │
└──────────┘                    └──────────┘


Step 2: User makes request
┌──────────┐                    ┌──────────┐
│  Client  │─── JWT token ─────→│  Server  │
└──────────┘                    └──────────┘
                                      ↓
                                 Verify JWT signature
                                 (no database lookup!)
                                      ↓
                                 Extract user from token
                                      ↓
                                 Process request
```

**How it works:**

- Server creates a JWT token with user info inside
- Client stores token (not server!)
- Server just validates token - no storage needed!

**Benefits of JWT:**

- ✅ Stateless (server doesn't store anything)
- ✅ Easy to scale across multiple servers
- ✅ Works great with mobile apps
- ✅ Token contains all info needed
- ✅ Can be shared across different services

---

### Side-by-Side Comparison

```
┌──────────────────┬─────────────────┬──────────────────┐
│                  │   SESSIONS      │      JWT         │
├──────────────────┼─────────────────┼──────────────────┤
│ Server Storage   │ ✅ YES          │ ❌ NO (stateless)│
│ Scalability      │ ❌ Hard         │ ✅ Easy          │
│ Mobile Apps      │ ⚠️  Limited     │ ✅ Great         │
│ Multiple Servers │ ❌ Complex      │ ✅ Simple        │
│ Instant Revoke   │ ✅ Easy         │ ❌ Hard          │
│ Payload Size     │ ✅ Small cookie │ ⚠️  Larger token │
└──────────────────┴─────────────────┴──────────────────┘
```

**When to use what?**

Use **Sessions** when:

- Traditional web application
- Single server
- Need instant logout/revoke

Use **JWT** when:

- REST API (like our Movie Rating API!)
- Mobile applications
- Microservices architecture
- Need to scale horizontally

---

## 🎫 Part 3: What is JWT? (20 minutes)

### JWT = JSON Web Token

Think of JWT like a **concert ticket** 🎫:

```
┌────────────────────────────────┐
│  CONCERT TICKET                │
├────────────────────────────────┤
│  Name: Zhang Wei               │
│  Seat: A15                     │
│  Concert: Rock Festival        │
│  Date: 2024-11-20              │
│  Valid until: 23:59            │
│                                │
│  [BARCODE/SIGNATURE]           │
└────────────────────────────────┘
```

This ticket contains:

- ✅ Your identity (Name: Zhang Wei)
- ✅ What you can do (Seat: A15)
- ✅ When it expires (Valid until: 23:59)
- ✅ Security feature (Barcode to prevent fake tickets)

**JWT works the same way!** It's a digital ticket that proves who you are and what you're allowed to do.

---

### Why Do We Need JWT?

#### The Problem Without JWT

**Imagine a restaurant where you order delivery:**

```
❌ OLD WAY (Without JWT):

You call: "I want a pizza"
Restaurant: "What's your address?"
You: "123 Main Street"

5 minutes later...
You call: "Where's my pizza?"
Restaurant: "Who are you? What did you order?"
You: "I'm Zhang Wei, I ordered pizza to 123 Main Street"
Restaurant: "Let me check... oh yes, found it!"

10 minutes later...
You call: "Is it ready?"
Restaurant: "Who are you again?"
You: "Zhang Wei! 123 Main Street! Pizza!"
```

**Every time you call, you must repeat everything!** 😤

---

#### The Solution With JWT

```
✅ NEW WAY (With JWT):

You call: "I want a pizza"
Restaurant: "OK! Here's your order number: #ABC123"

5 minutes later...
You call: "Order #ABC123 - where's my pizza?"
Restaurant: "Checking #ABC123... It's being prepared!"

10 minutes later...
You call: "Order #ABC123 - is it ready?"
Restaurant: "Checking #ABC123... Yes! On the way!"
```

**With order number #ABC123, the restaurant immediately knows everything about your order!** 🎉

**JWT is like this order number** - it contains all the information needed, so you don't have to repeat yourself!

---

### JWT Structure: The 3 Parts

A JWT has **3 parts** separated by dots (`.`):

```
┌─────────────────── JWT TOKEN ───────────────────┐
│                                                  │
│  PART 1       .    PART 2        .    PART 3    │
│  HEADER            PAYLOAD            SIGNATURE  │
│                                                  │
└──────────────────────────────────────────────────┘
```

**Visual breakdown:**

```
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9
└────────────── HEADER ──────────────┘

                                     .  ← Separator (dot)

eyJ1c2VySWQiOjEsInVzZXJuYW1lIjoiemhhbmd3ZWkiLCJyb2xlIjoiVVNFUiJ9
└──────────────────────────── PAYLOAD ────────────────────────────┘

                                                                    .  ← Separator (dot)

SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c
└──────────── SIGNATURE ────────────┘
```

**Think of it like a sandwich:**

```
🍞 Top bread    = HEADER     (what type of token)
🥗 Filling      = PAYLOAD    (the actual data)
🍞 Bottom bread = SIGNATURE  (proof it's authentic)
```

---

### Part 1: Header (The Type of Token)

**What it contains:**

```json
{
  "alg": "HS256",
  "typ": "JWT"
}
```

**Translation in simple words:**

- `"alg": "HS256"` → "I use HMAC-SHA256 algorithm for security"
- `"typ": "JWT"` → "I am a JWT token"

**Real-life analogy:** Like the label on a bottle 🏷️

```
┌──────────────┐
│  COCA-COLA   │  ← This tells you what type of drink it is
│  500 ML      │
└──────────────┘
```

The header tells the server: "This is a JWT token, and here's how to verify it"

---

### Part 2: Payload (The Actual Data)

**What it contains:**

```json
{
  "userId": 1,
  "username": "zhangwei",
  "role": "USER",
  "iat": 1700000000,
  "exp": 1700086400
}
```

**Translation in simple words:**

- `"userId": 1` → User ID is 1
- `"username": "zhangwei"` → Username is zhangwei
- `"role": "USER"` → This person is a regular USER (not ADMIN)
- `"iat": 1700000000` → Token created at this time (timestamp)
- `"exp": 1700086400"` → Token expires at this time (timestamp)

**Real-life analogy:** Like your ID card 🪪

```
┌─────────────────────────┐
│  ID CARD                │
├─────────────────────────┤
│  Name: Zhang Wei        │
│  ID: 1                  │
│  Type: Citizen          │
│  Issued: 2024-01-15     │
│  Expires: 2034-01-15    │
└─────────────────────────┘
```

⚠️ **IMPORTANT:** The payload is **NOT encrypted** - anyone can read it!

- ✅ OK to put: username, user ID, roles
- ❌ NEVER put: passwords, credit card numbers, secrets

**Example of what you can see:**

If you go to https://jwt.io and paste a JWT token, you can see the payload!
It's like reading the text on an ID card - no special key needed.

---

### Part 3: Signature (Proof of Authenticity)

**What it does:** Proves the token hasn't been tampered with

**How it's created:**

```
Step 1: Take the HEADER
Step 2: Take the PAYLOAD
Step 3: Combine them with a SECRET KEY (only server knows this!)
Step 4: Use a mathematical algorithm (HMAC-SHA256)
Step 5: Result = SIGNATURE
```

**Real-life analogy:** Like a wax seal on an old letter 💌

```
Original Letter:
┌─────────────────────────┐
│  Dear Zhang Wei,        │
│                         │
│  You are invited...     │
│                         │
│  [WAX SEAL] 🔴         │ ← If broken, letter was opened!
└─────────────────────────┘
```

**Example of tampering:**

```
❌ HACKER TRIES TO CHANGE THE TOKEN:

Original payload:
{
  "username": "zhangwei",
  "role": "USER"
}

Hacker changes to:
{
  "username": "zhangwei",
  "role": "ADMIN"  ← Changed from USER to ADMIN!
}

BUT! The signature is now wrong!
Server checks: "Wait, this signature doesn't match!"
Result: ❌ TOKEN REJECTED!
```

The signature ensures:

- ✅ Token was created by our server (has correct secret key)
- ✅ Token hasn't been modified
- ✅ Token is authentic

---

### 💭 Quick Check - Part 2

Think about these questions:

1. **If someone steals my JWT token, can they change the "role" from USER to ADMIN?** Why or why not?

2. **Can I put my password in the JWT payload?** Why or why not?

3. **What happens if I change just one letter in the payload?**

[Discuss for 2 minutes]

---

## 🚀 Part 4: Complete JWT Workflow (15 minutes)

Let's follow Zhang Wei's complete journey with JWT!

### 🎬 Scene 1: Registration (First Time)

```
Day 1 - Zhang Wei creates an account

Zhang Wei's Browser              Server Database
──────────────────────────────────────────────────

"I want to create account"
Username: zhangwei
Password: MyPass123!     →       1. Check if username exists
                                    ✓ zhangwei is available!

                                 2. Encrypt password
                                    MyPass123! → $2a$10$abc...xyz
                                    (BCrypt encryption)

                                 3. Save to database
                                    ┌──────────────────────┐
                                    │ User Table           │
                                    ├──────────────────────┤
                                    │ id: 1                │
                                    │ username: zhangwei   │
                                    │ password: $2a$10$... │
                                    │ role: USER           │
                                    └──────────────────────┘

"账号创建成功!" ✅       ←       "Success! You can now login"
```

**Key point:** Password is NEVER stored as plain text! Always encrypted! 🔒

---

### 🎬 Scene 2: Login (Getting the JWT)

```
Day 2 - Zhang Wei wants to login

Zhang Wei's Browser              Server
──────────────────────────────────────────────────

1. Zhang Wei opens login page and enters:
   Username: zhangwei
   Password: MyPass123!

   Click [LOGIN] button    →


2. Server receives request
                                 POST /api/auth/login
                                 {
                                   "username": "zhangwei",
                                   "password": "MyPass123!"
                                 }


3. Server verifies                 Step 1: Find user in database
                                    ✓ Found! zhangwei exists

                                    Step 2: Check password
                                    Compare MyPass123! with $2a$10$...
                                    ✓ Match! Password correct

                                    Step 3: Create JWT token

                                    Header:
                                    {
                                      "alg": "HS256",
                                      "typ": "JWT"
                                    }

                                    Payload:
                                    {
                                      "userId": 1,
                                      "username": "zhangwei",
                                      "role": "USER",
                                      "iat": 1700000000,
                                      "exp": 1700086400
                                    }

                                    Signature:
                                    Sign with secret key: "mySecretKey123"

                                    Final token:
                                    eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.
                                    eyJ1c2VySWQiOjEsInVzZXJuYW1lIjoiemhhbmd3ZWkifQ.
                                    abc123xyz789...


4. Zhang Wei receives token ←      Response 200 OK:
                                    {
                                      "token": "eyJhbGci..."
                                    }


5. Browser saves token
   localStorage.setItem('token', 'eyJhbGci...')

   ✅ Token saved! Zhang Wei is now logged in!
```

---

### 🎬 Scene 3: Making an Authenticated Request

```
10 minutes later - Zhang Wei wants to rate a movie

Zhang Wei's Browser              Server
──────────────────────────────────────────────────

1. Zhang Wei clicks "给这部电影打5星" (Rate this movie 5 stars)

   Browser automatically adds token:
   POST /api/ratings

   Headers:
   Authorization: Bearer eyJhbGci...

   Body:
   {
     "movieId": 5,
     "stars": 5,
     "comment": "非常棒的电影！"
   }
                            →


2. Server receives request         POST /api/ratings
                                    Authorization: Bearer eyJhbGci...


3. Server validates JWT             Step 1: Extract token
                                     Remove "Bearer " prefix
                                     Token: eyJhbGci...

                                     Step 2: Verify signature
                                     Recalculate with secret key
                                     ✓ Match! Token is authentic

                                     Step 3: Check expiration
                                     exp: 1700086400
                                     now: 1700000600
                                     ✓ Not expired! Valid

                                     Step 4: Extract user info
                                     userId: 1
                                     username: zhangwei
                                     role: USER


4. Server processes request         Check: Can USER add ratings?
                                     ✓ Yes! Allowed

                                     Save to database:
                                     ┌────────────────────────┐
                                     │ Rating Table           │
                                     ├────────────────────────┤
                                     │ id: 1                  │
                                     │ userId: 1 (zhangwei)   │
                                     │ movieId: 5             │
                                     │ stars: 5               │
                                     │ comment: "非常棒!"      │
                                     └────────────────────────┘


5. Response sent back        ←        Response 201 CREATED:
                                       {
                                         "id": 1,
                                         "userName": "zhangwei",
                                         "stars": 5,
                                         "comment": "非常棒的电影!",
                                         "createdAt": "2024-11-20T10:30:00"
                                       }


6. Zhang Wei sees success message
   ✅ "评价已添加！" (Your rating has been added!)
```

**Important:** Notice the server didn't need to look up any session! All info was in the JWT token itself!

---

### 🎬 Scene 4: Unauthorized Request

```
15 minutes later - Zhang Wei tries to delete a movie

Zhang Wei's Browser              Server
──────────────────────────────────────────────────

1. Zhang Wei clicks "删除这部电影" (Delete this movie)

   Browser sends:
   DELETE /api/movies/5

   Headers:
   Authorization: Bearer eyJhbGci...
                            →


2. Server validates JWT             ✓ Token signature valid
                                     ✓ Token not expired
                                     ✓ User: zhangwei
                                     ✓ Role: USER


3. Server checks permissions        DELETE movies requires: ADMIN role
                                     zhangwei has: USER role
                                     ❌ NOT AUTHORIZED!


4. Server rejects request    ←      Response 403 FORBIDDEN:
                                     {
                                       "error": "Access Denied",
                                       "message": "Permission denied"
                                     }


5. Zhang Wei sees error
   ❌ "错误：您没有权限删除电影"
      (Error: You don't have permission to delete movies)
```

---

### 🎬 Scene 5: Token Expires

```
25 hours later - Zhang Wei tries to rate another movie

Zhang Wei's Browser              Server
──────────────────────────────────────────────────

1. Zhang Wei clicks "评价电影"

   Browser sends old token:
   Authorization: Bearer eyJhbGci...
                            →


2. Server validates JWT             Step 1: Verify signature
                                     ✓ Signature valid

                                     Step 2: Check expiration
                                     exp: 1700086400
                                     now: 1700090000
                                     ❌ Token expired!


3. Server rejects request    ←      Response 401 UNAUTHORIZED:
                                     {
                                       "error": "Token expired",
                                       "message": "Please login again"
                                     }


4. Browser shows message and redirects to login
   "令牌已过期，请重新登录"
   (Token expired, please login again)
```

---

### The Complete JWT Journey - Summary

```
┌─────────────────────────────────────────────────┐
│                                                 │
│  1. REGISTRATION (一次)                         │
│     User creates account                        │
│     Password encrypted and saved                │
│                                                 │
│  2. LOGIN (登录)                                │
│     User provides credentials                   │
│     Server validates and creates JWT            │
│     Client stores token                         │
│                                                 │
│  3. MAKE REQUESTS (发送请求)                    │
│     Client sends token with each request        │
│     Server validates token (no DB lookup!)      │
│     Server checks permissions                   │
│     Server processes if authorized              │
│                                                 │
│  4. TOKEN EXPIRES (令牌过期)                    │
│     After 24 hours, token no longer valid       │
│     User must login again                       │
│     New token issued                            │
│                                                 │
└─────────────────────────────────────────────────┘
```

**Remember:**

- 🎫 JWT = Your digital ticket (数字通行证)
- 🔐 Send with every request (每次请求都要携带)
- ⏰ Has expiration time (会过期)
- 🚫 Can't be faked - signature protects it (无法伪造)
- 👤 Contains your identity and role (包含身份和角色)
- 💾 Server doesn't store it - you keep it! (服务器不存储)

---

### 💭 Quick Check - Part 3

Final questions:

1. **What are the 3 steps that happen when the server receives a JWT?**

   - Hint: Verify **_, Check _**, Extract \_\_\_

2. **Why did Zhang Wei's request fail in Scene 4?**

   - Was the token invalid?
   - Was the token expired?
   - Or something else?

3. **If Zhang Wei's token is valid for 24 hours, and he doesn't use the app for 2 days, what happens when he tries to use it?**

---

## 📊 Part 5: JWT vs Sessions - Quick Recap

### Visual Comparison

```
SESSIONS:                          JWT:
┌──────────┐                      ┌──────────┐
│  Client  │                      │  Client  │
│  Cookie  │                      │  Token   │
└────┬─────┘                      └────┬─────┘
     │                                 │
     │ Session ID                      │ Full token
     │                                 │
     ↓                                 ↓
┌──────────┐                      ┌──────────┐
│  Server  │                      │  Server  │
│          │                      │          │
│ ┌──────┐ │                      │ (nothing │
│ │ SESS │ │ ← Must store         │  stored) │
│ │ IONS │ │   all sessions       │          │
│ └──────┘ │                      │          │
└──────────┘                      └──────────┘
```

### When to Use Each

| Scenario              | Use Sessions | Use JWT |
| --------------------- | ------------ | ------- |
| REST API              | ❌           | ✅      |
| Mobile App            | ❌           | ✅      |
| Traditional Web App   | ✅           | ⚠️      |
| Microservices         | ❌           | ✅      |
| Need instant logout   | ✅           | ❌      |
| Scale to many servers | ❌           | ✅      |

**For our Movie Rating API:** We will use JWT! ✅

---

## 📝 Summary - Part 1

### Key Concepts You Learned

1. **Authentication vs Authorization**

   - Authentication = Who you are (身份验证)
   - Authorization = What you can do (权限验证)

2. **Sessions vs JWT**

   - Sessions: Server stores everything
   - JWT: Client stores token, server just validates

3. **JWT Structure**

   ```
   Header.Payload.Signature

   Header → Type and algorithm
   Payload → User data (not secret!)
   Signature → Proof of authenticity
   ```

4. **JWT Workflow**

   ```
   Register → Login → Get Token → Use Token → Token Expires
   ```

5. **JWT Advantages**
   - ✅ Stateless (no server storage)
   - ✅ Easy to scale
   - ✅ Perfect for REST APIs
   - ✅ Works with mobile apps

---

## 🎯 Prepare for Part 2

In Part 2 (next session), you will learn:

1. How to implement JWT in Spring Boot
2. Spring Security components
3. Password encryption with BCrypt
4. Creating the authentication endpoints
5. Protecting your API endpoints

**Homework:**

- Review this lecture
- Make sure you understand the 3 parts of JWT
- Think about how you would add authentication to your Movie API
- Draw the workflow on paper to understand it better

---

## ❓ Common Questions

**Q: Can I use the same JWT for multiple requests?**  
A: Yes! That's the point. Use the same token until it expires.

**Q: What happens when the token expires?**  
A: The user must login again to get a new token.

**Q: Is JWT secure?**  
A: Yes, if used correctly: strong secret key, HTTPS, reasonable expiration times.

**Q: Can someone steal my JWT?**  
A: If they get your token (like getting your concert ticket), yes they can use it. That's why we use HTTPS and store tokens securely.

**Q: Can I change the token after it's generated?**  
A: No! Any change will break the signature and the server will reject it.

---

**See you in Part 2! 🚀**
