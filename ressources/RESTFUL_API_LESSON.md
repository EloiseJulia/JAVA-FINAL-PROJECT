# J07: Introduction to RESTful APIs

**Objectives:** Understand what APIs are, why they exist, and how to build your first REST API

**Prerequisites:** Java, Maven, VS Code installed (see Setup Guide)

---

## Part 1: What is an API?

### 1.1 The Problem APIs Solve

**Scenario 1: Restaurant Menu Website**

Imagine you're building a restaurant website. You need to:

- Show the menu on the website
- Show the same menu in a mobile app
- Let other apps (like food delivery services) access your menu

**Bad Solution:** Copy-paste the menu everywhere

- If you change a dish price, you update it in 10 places
- Mobile app has different code than website
- Food delivery apps can't automatically get your menu

**Good Solution: API**

- Menu data stored in ONE place (your server)
- Website asks: "Give me the menu" → Gets menu as data
- Mobile app asks: "Give me the menu" → Gets same data
- Delivery apps ask: "Give me the menu" → Gets same data

**API = A way for programs to ask for data and get answers**

### 1.2 Real-World API Examples

**Example 1: Weather Apps**

When you open a weather app:

1. App asks weather API: "What's the temperature in Beijing?"
2. API responds: `{"temperature": 15, "condition": "cloudy"}`
3. App displays: "15°C, Cloudy ☁️"

The app doesn't know HOW to predict weather. It just asks the API!

**Example 2: Login with WeChat/Google**

When you see "Login with WeChat" button:

1. Website asks WeChat API: "Who is this user?"
2. WeChat responds: `{"name": "Zhang Wei", "id": "12345"}`
3. Website creates your account

**Example 3: Online Shopping**

When you buy something:

1. Website asks Payment API: "Process 50 RMB payment"
2. API responds: `{"status": "success", "transaction_id": "ABC123"}`
3. Website shows: "Payment successful!"

### 1.3 What is an API (Formal Definition)?

**API = Application Programming Interface**

Think of it as a **menu at a restaurant**:

- You don't go into the kitchen
- You look at the menu (list of what you can ask for)
- You tell the waiter what you want
- The waiter brings you what you ordered

In programming:

- **Kitchen** = Server with data
- **Menu** = API documentation (list of available requests)
- **Waiter** = The API itself
- **Your order** = Your request
- **Your food** = Response data

### 1.4 Web APIs vs Other APIs

**Web API:** Communication over the internet using HTTP

- Example: `https://api.weather.com/temperature?city=Beijing`
- Used by websites, mobile apps, other servers

**Other types of APIs:**

- Library APIs (Java ArrayList, Python functions)
- Operating System APIs (open file, create window)
- Hardware APIs (access camera, GPS)

**In this course, we focus on Web APIs (REST APIs).**

---

## Part 2: What is REST?

### 2.1 REST Explained Simply

**REST = REpresentational State Transfer**

Fancy name for a simple idea: **Use URLs and HTTP methods to work with data**

**Think of it like file operations:**

| File Operation | REST API         | HTTP Method | URL Example   |
| -------------- | ---------------- | ----------- | ------------- |
| List files     | Get all students | GET         | `/students`   |
| Read file      | Get one student  | GET         | `/students/1` |
| Create file    | Create student   | POST        | `/students`   |
| Update file    | Update student   | PUT         | `/students/1` |
| Delete file    | Delete student   | DELETE      | `/students/1` |

### 2.2 HTTP Methods (The Verbs)

**GET** - Retrieve data

- "Show me all students"
- "Show me student #5"
- Safe to repeat, doesn't change anything

**POST** - Create new data

- "Add this new student"
- Creates something new each time

**PUT** - Update existing data

- "Change student #5's information"
- Replaces existing data

**DELETE** - Remove data

- "Delete student #5"
- Removes the data

### 2.3 URLs (The Nouns - Resources)

REST APIs use URLs to identify **resources** (things):

```
GET    /students           → Get all students
GET    /students/5         → Get student with ID 5
POST   /students           → Create a new student
PUT    /students/5         → Update student 5
DELETE /students/5         → Delete student 5
```

**Resource naming rules:**

- Use plural nouns: `/students` not `/student`
- Use IDs to specify one item: `/students/5`
- Nesting for relationships: `/students/5/courses` (courses for student 5)

### 2.4 Anatomy of HTTP Requests and Responses

**Think of HTTP requests like sending a letter:**

```
┌─────────────────────────────────┐
│  HTTP REQUEST (Letter)          │
├─────────────────────────────────┤
│ ENVELOPE (Request Line)         │
│ ➜ Method: GET                   │
│ ➜ URL: /api/students/5          │
│                                 │
│ METADATA (Headers)              │
│ ➜ Content-Type: application/json│
│ ➜ Authorization: Bearer token123│
│                                 │
│ LETTER CONTENT (Body)           │
│ ➜ { "name": "Zhang Wei" }      │
│   (only for POST/PUT)           │
└─────────────────────────────────┘
```

#### Request Line (The Envelope)

**Contains:**

- **Method:** What action? (GET, POST, PUT, DELETE)
- **URL:** Which resource? (`/api/students/5`)
- **HTTP Version:** Usually HTTP/1.1 or HTTP/2

**Example:**

```http
POST /api/students HTTP/1.1
```

#### Headers (Metadata - Extra Information)

**Headers = Key-value pairs giving context about the request**

**Common Request Headers:**

| Header          | Purpose                       | Example            |
| --------------- | ----------------------------- | ------------------ |
| `Content-Type`  | What format is the data?      | `application/json` |
| `Accept`        | What format do you want back? | `application/json` |
| `Authorization` | Who are you? (login token)    | `Bearer abc123`    |
| `User-Agent`    | What app is making request?   | `Mozilla/5.0`      |

**Example:**

```http
POST /api/students HTTP/1.1
Content-Type: application/json
Accept: application/json
Authorization: Bearer mytoken123
```

**Think of headers like:**

- Writing on the envelope: "Urgent!", "Fragile!"
- They give extra instructions about how to handle the request

#### Body (The Actual Data)

**Body = The main content of your request**

**Only used with POST and PUT** (creating or updating data)

**Example - Creating a student:**

```http
POST /api/students HTTP/1.1
Content-Type: application/json

{
  "name": "Zhang Wei",
  "email": "zhang@uni.edu",
  "major": "Computer Science",
  "year": 3
}
```

**GET and DELETE usually don't have a body** (you're just asking for something or deleting by ID)

#### Complete Request Example

**Real HTTP request when you create a student:**

```http
POST /api/students HTTP/1.1
Host: localhost:8080
Content-Type: application/json
Accept: application/json
Content-Length: 95

{
  "name": "Zhang Wei",
  "email": "zhang@uni.edu",
  "major": "Computer Science",
  "year": 3
}
```

**Breaking it down:**

1. **Request Line:** `POST /api/students HTTP/1.1`
   - Action: Create (POST)
   - Resource: /api/students
2. **Headers:** (4 lines)
   - Where to send: `localhost:8080`
   - Data format: `application/json`
   - What format I want back: `application/json`
   - How big is my data: `95 bytes`
3. **Empty line** (separates headers from body)

4. **Body:** The JSON data

---

### 2.5 HTTP Response Structure

**Response = The server's answer**

```
┌─────────────────────────────────┐
│  HTTP RESPONSE (Reply Letter)   │
├─────────────────────────────────┤
│ STATUS LINE                     │
│ ➜ HTTP/1.1 200 OK               │
│                                 │
│ RESPONSE HEADERS                │
│ ➜ Content-Type: application/json│
│ ➜ Content-Length: 89            │
│                                 │
│ RESPONSE BODY                   │
│ ➜ {                             │
│     "id": 1,                    │
│     "name": "Zhang Wei",        │
│     "major": "CS"               │
│   }                             │
└─────────────────────────────────┘
```

#### Status Line

**Contains:**

- HTTP Version
- **Status Code** (3-digit number)
- Status Text

**Example:**

```http
HTTP/1.1 200 OK
HTTP/1.1 404 Not Found
HTTP/1.1 500 Internal Server Error
```

#### Response Headers

**Common Response Headers:**

| Header           | Purpose                 | Example                         |
| ---------------- | ----------------------- | ------------------------------- |
| `Content-Type`   | Format of response data | `application/json`              |
| `Content-Length` | Size of response        | `1234` bytes                    |
| `Date`           | When response was sent  | `Wed, 21 Oct 2024 07:28:00 GMT` |
| `Server`         | What server software    | `Apache/2.4.1`                  |

#### Response Body

**The actual data you asked for**

**Example response to GET /api/students/1:**

```json
{
  "id": 1,
  "name": "Zhang Wei",
  "email": "zhang@uni.edu",
  "major": "Computer Science",
  "year": 3
}
```

#### Complete Response Example

**Real HTTP response:**

```http
HTTP/1.1 200 OK
Content-Type: application/json
Content-Length: 89
Date: Wed, 13 Nov 2024 10:30:00 GMT
Server: Apache-Coyote/1.1

{
  "id": 1,
  "name": "Zhang Wei",
  "email": "zhang@uni.edu",
  "major": "Computer Science",
  "year": 3
}
```

---

### 2.6 Request/Response Examples for Each Method

#### GET Request (No Body)

**Request:**

```http
GET /api/students/5 HTTP/1.1
Host: localhost:8080
Accept: application/json
```

**Response:**

```http
HTTP/1.1 200 OK
Content-Type: application/json

{
  "id": 5,
  "name": "Li Na",
  "major": "Software Engineering"
}
```

#### POST Request (Has Body)

**Request:**

```http
POST /api/students HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "name": "Wang Fang",
  "major": "Data Science",
  "year": 1
}
```

**Response:**

```http
HTTP/1.1 201 Created
Content-Type: application/json

{
  "id": 6,
  "name": "Wang Fang",
  "major": "Data Science",
  "year": 1
}
```

#### PUT Request (Has Body)

**Request:**

```http
PUT /api/students/5 HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "name": "Li Na",
  "major": "Artificial Intelligence",
  "year": 3
}
```

**Response:**

```http
HTTP/1.1 200 OK
Content-Type: application/json

{
  "id": 5,
  "name": "Li Na",
  "major": "Artificial Intelligence",
  "year": 3
}
```

#### DELETE Request (No Body)

**Request:**

```http
DELETE /api/students/5 HTTP/1.1
Host: localhost:8080
```

**Response:**

```http
HTTP/1.1 200 OK
Content-Type: application/json

{
  "success": true,
  "message": "Student deleted"
}
```

---

### 2.7 Important Headers You'll Use

#### Content-Type (Critical!)

**Tells the server what format your data is in**

**Common values:**

- `application/json` - JSON data (most common for REST APIs)
- `application/xml` - XML data
- `text/html` - HTML webpage
- `text/plain` - Plain text
- `multipart/form-data` - File uploads

**Why it matters:**

```http
POST /api/students
Content-Type: application/json    ← Server knows to parse as JSON

{"name": "Zhang Wei"}
```

**Without Content-Type, server might not understand your data!**

#### Accept Header

**Tells the server what format you want the response in**

```http
GET /api/students
Accept: application/json    ← "Please send me JSON"
```

Server responds with:

```http
HTTP/1.1 200 OK
Content-Type: application/json    ← "Here's JSON as you requested"

[{"id": 1, "name": "Zhang Wei"}]
```

#### Authorization Header

**Proves who you are (like showing ID)**

```http
GET /api/students
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

This header is used for authentication when needed.

---

### 2.8 Query Parameters vs Body

**Two ways to send data:**

#### Query Parameters (in URL)

**For GET requests - filtering/searching**

```http
GET /api/students?major=CS&year=3 HTTP/1.1
```

**When to use:**

- Simple filters
- Searches
- Pagination (page=2, limit=10)
- Sorting (sort=name)

**Advantages:**

- Easy to bookmark
- Can share URL
- Works with GET

#### Request Body (in JSON)

**For POST/PUT - creating/updating**

```http
POST /api/students HTTP/1.1
Content-Type: application/json

{
  "name": "Zhang Wei",
  "email": "zhang@uni.edu",
  "major": "Computer Science",
  "year": 3
}
```

**When to use:**

- Creating new resources
- Updating resources
- Complex data
- Sensitive data (not visible in URL)

**Rule of thumb:**

- GET requests → Query parameters
- POST/PUT requests → Request body

### 2.9 HTTP Status Codes

Think of these as **text message reactions**:

| Code                 | Meaning           | Real Life Example                      |
| -------------------- | ----------------- | -------------------------------------- |
| **200 OK**           | ✅ Success        | "Here's what you asked for"            |
| **201 Created**      | ✅ Created        | "I created it, here it is"             |
| **400 Bad Request**  | ❌ Your mistake   | "Your message doesn't make sense"      |
| **404 Not Found**    | ❌ Doesn't exist  | "I can't find what you're looking for" |
| **500 Server Error** | 💥 Server problem | "Something broke on my end"            |

### 2.10 JSON Format

**JSON = JavaScript Object Notation**

It's just a way to write data that both humans and computers can read.

**One Student:**

```json
{
  "id": 1,
  "name": "Zhang Wei",
  "email": "zhang@university.edu",
  "major": "Computer Science"
}
```

**List of Students:**

```json
[
  {
    "id": 1,
    "name": "Zhang Wei",
    "major": "Computer Science"
  },
  {
    "id": 2,
    "name": "Li Na",
    "major": "Software Engineering"
  }
]
```

**Rules:**

- Wrap keys and strings in quotes: `"name": "value"`
- Separate items with commas
- Objects use `{ }`, arrays use `[ ]`

---

## Part 3: Building REST APIs with Spring Boot

### 3.1 What is Spring Boot? (Clear Explanation)

**You already know:**

- Java (programming language)
- Maven (downloads libraries and builds your project)
- VS Code (where you write code)

**Spring Boot is a LIBRARY (not a tool)**

- Maven downloads Spring Boot (like it downloads any library)
- Spring Boot provides Java classes to build web applications easily
- Think of it like: Maven downloads GSON, you use GSON to parse JSON

**Analogy:**

```
Java = The language you speak
Maven = Your shopping tool (buys ingredients)
Spring Boot = A recipe book (tells you how to cook web apps)
Your Code = The actual dish you make
```

**What Spring Boot does:**

- Provides ready-made classes for handling HTTP requests
- Starts a web server automatically (Tomcat)
- Converts JSON ↔ Java objects automatically
- Makes building REST APIs MUCH easier than doing it manually

**Without Spring Boot:**

```java
// 100 lines of code to:
// - Start server
// - Parse HTTP request
// - Convert JSON to Java
// - Send response
```

**With Spring Boot:**

```java
@GetMapping("/students")
public List<Student> getStudents() {
    return students; // Spring Boot does everything else!
}
```

### 3.2 Spring Boot Project Structure

When you create a Spring Boot project, you get:

```
student-api/
├── pom.xml                    ← Maven file (lists Spring Boot as dependency)
└── src/main/java/
    └── com/university/api/
        ├── StudentApiApplication.java   ← Starts your app
        ├── model/
        │   └── Student.java             ← Data class (like a struct)
        └── controller/
            └── StudentController.java   ← Your REST API endpoints
```

**Key Files:**

**1. pom.xml** - Maven configuration

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
```

This tells Maven: "Download Spring Boot library"

**2. StudentApiApplication.java** - Starting point

```java
@SpringBootApplication  // Magic annotation that sets everything up
public class StudentApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudentApiApplication.class, args);
        // This starts the web server
    }
}
```

**3. Student.java** - Your data

```java
public class Student {
    private Long id;
    private String name;
    private String major;
    // getters and setters
}
```

**4. StudentController.java** - Your API endpoints

```java
@RestController  // "This class handles HTTP requests"
public class StudentController {

    @GetMapping("/students")  // "Handle GET requests to /students"
    public List<Student> getAllStudents() {
        return students;
    }
}
```

### 3.3 Key Annotations (Magic Comments)

Spring Boot uses **annotations** (special comments starting with `@`) to configure your API:

| Annotation                | Meaning                              |
| ------------------------- | ------------------------------------ |
| `@RestController`         | "This class handles HTTP requests"   |
| `@GetMapping("/path")`    | "Handle GET requests to this URL"    |
| `@PostMapping("/path")`   | "Handle POST requests to this URL"   |
| `@PutMapping("/path")`    | "Handle PUT requests to this URL"    |
| `@DeleteMapping("/path")` | "Handle DELETE requests to this URL" |
| `@PathVariable`           | "Get the ID from the URL"            |
| `@RequestBody`            | "Get the JSON data from the request" |

**Example:**

```java
@GetMapping("/students/{id}")
public Student getStudent(@PathVariable Long id) {
    // {id} in URL becomes the 'id' parameter
    return findStudentById(id);
}
```

### 3.4 How Spring Boot Works (Simple Explanation)

**When you run your app:**

1. Spring Boot starts a web server on port 8080
2. Looks for classes with `@RestController`
3. Looks for methods with `@GetMapping`, `@PostMapping`, etc.
4. Creates a routing table:
   ```
   GET /students         → calls getAllStudents()
   GET /students/5       → calls getStudent(5)
   POST /students        → calls createStudent()
   ```

**When someone makes a request:**

1. Request arrives: `GET http://localhost:8080/students/5`
2. Spring Boot finds matching method: `getStudent(id)`
3. Calls your method with `id=5`
4. Takes your return value, converts to JSON
5. Sends response back

**You just write simple Java methods, Spring Boot handles everything else!**

---

## Part 4: Testing APIs with REST Client Extension

### 4.1 Why We Need REST Client

**The Problem:**

- Your API runs on your computer (server)
- You need to send it HTTP requests to test it
- How do you send: `POST /students` with JSON data?

**Solutions:**

- Write a whole website? (Too slow)
- Write curl commands? (Hard to remember)
- **Use REST Client extension!** (Easy, text-based, integrated in VS Code)

### 4.2 What is REST Client?

**REST Client = A VS Code extension to send HTTP requests using simple `.http` files**

Like writing requests in a text file, but they actually work:

- Create `.http` files in your project
- Write requests in plain text format
- Click "Send Request" that appears above each request
- See formatted JSON responses

**Features:**

- **Built into VS Code** - no separate app needed!
- **100% free** - no limitations (unlike Thunder Client)
- **Git-friendly** - `.http` files can be committed and shared!
- Simple text format (easy to read and write)
- See formatted JSON responses
- Share test files easily with classmates
- **Perfect for learning** - you see exactly what's being sent

### 4.3 REST Client Interface

**How it works:**

1. You create a file: `api-tests.http` in your project
2. You write requests in plain text
3. "Send Request" link appears above each request
4. Click it, and see response in a new panel

```
┌─────────────────────────────────────────────────────────┐
│  VS Code - Two Panel View                               │
├──────────────────────────┬──────────────────────────────┤
│  api-tests.http          │  Response Panel              │
│                          │                              │
│  ### Get All Students    │  HTTP/1.1 200 OK             │
│  GET http://localhost... │  Content-Type: application..│
│       ↑                  │                              │
│  "Send Request" appears  │  [                           │
│                          │    {                         │
│  ### Create Student      │      "id": 1,                │
│  POST http://localhost.. │      "name": "Zhang Wei",    │
│  Content-Type: applic... │      "major": "CS"           │
│                          │    }                         │
│  {                       │  ]                           │
│    "name": "Zhang Wei",  │                              │
│    "major": "CS"         │  Status: 200 OK              │
│  }                       │  Time: 45ms                  │
│                          │                              │
└──────────────────────────┴──────────────────────────────┘
```

**What you see in `.http` files:**

- `###` = Comment/separator
- `GET/POST/PUT/DELETE` = HTTP method
- URL on same line as method
- Headers below (like `Content-Type: application/json`)
- Empty line, then body (for POST/PUT)

### 4.4 Creating Your First Request with REST Client

**Step 1: Create the test file**

In your `student-api` project:

1. Right-click in Explorer → New File
2. Name it: `api-tests.http`
3. **Important:** Extension must be `.http`

**Step 2: Write your first request**

```http
### Get All Students
GET http://localhost:8080/api/students
```

**Step 3: Send the request**

1. Make sure your Spring Boot app is running (`mvn spring-boot:run`)
2. You'll see **"Send Request"** appear above the GET line
3. Click it
4. Response panel opens on the right

**Step 4: See the response**

```http
HTTP/1.1 200 OK
Content-Type: application/json

[
  {
    "id": 1,
    "name": "Zhang Wei",
    "major": "Computer Science"
  }
]
```

### 4.5 Complete Example File for Student API

**File: `api-tests.http`**

```http
### Variables (reusable)
@baseUrl = http://localhost:8080
@apiPath = /api/students

### 1. Health Check
GET {{baseUrl}}/actuator/health

### 2. Get All Students
GET {{baseUrl}}{{apiPath}}

### 3. Get Student by ID
GET {{baseUrl}}{{apiPath}}/1

### 4. Create New Student
POST {{baseUrl}}{{apiPath}}
Content-Type: application/json

{
  "name": "Zhang Wei",
  "email": "zhang.wei@university.edu",
  "major": "Computer Science",
  "year": 2
}

### 5. Create Another Student
POST {{baseUrl}}{{apiPath}}
Content-Type: application/json

{
  "name": "Li Na",
  "email": "li.na@university.edu",
  "major": "Software Engineering",
  "year": 3
}

### 6. Update Student
PUT {{baseUrl}}{{apiPath}}/1
Content-Type: application/json

{
  "name": "Zhang Wei",
  "email": "zhang.wei@updated.edu",
  "major": "Artificial Intelligence",
  "year": 3
}

### 7. Delete Student
DELETE {{baseUrl}}{{apiPath}}/1

### 8. Verify Deletion (should return 404)
GET {{baseUrl}}{{apiPath}}/1
```

### 4.6 REST Client Format Rules

**Basic Request Format:**

```http
### Comment describing the request
METHOD URL
Header1: value1
Header2: value2

request body (if POST/PUT)
```

**Important Rules:**

1. **Method and URL on same line:**

   ```http
   GET http://localhost:8080/api/students
   ```

2. **Headers below, one per line:**

   ```http
   POST http://localhost:8080/api/students
   Content-Type: application/json
   Accept: application/json
   ```

3. **Empty line before body:**

   ```http
   POST http://localhost:8080/api/students
   Content-Type: application/json
   ← Empty line required!
   {
     "name": "Zhang Wei"
   }
   ```

4. **Separate requests with `###`:**

   ```http
   ### First request
   GET http://localhost:8080/api/students

   ### Second request
   POST http://localhost:8080/api/students
   ```

### 4.7 Using Variables

**Variables make your tests reusable!**

**Define at the top:**

```http
@baseUrl = http://localhost:8080
@apiPath = /api/students
@contentType = application/json
```

**Use with `{{variableName}}`:**

```http
### Get All Students
GET {{baseUrl}}{{apiPath}}

### Create Student
POST {{baseUrl}}{{apiPath}}
Content-Type: {{contentType}}

{
  "name": "Zhang Wei"
}
```

**Benefits:**

- Change URL once, updates everywhere
- Easy to switch between localhost and production
- Share tests with classmates (they just change the variables)

### 4.8 Where REST Client Saves Data

**Good news: It's just text files in your project!**

```
student-api/
├── src/
├── api-tests.http          ← Your test file (you created it)
├── student-tests.http      ← Can have multiple .http files
└── pom.xml
```

**Git-friendly:**

```bash
# Add to Git
git add api-tests.http
git commit -m "Added API test cases"
git push

# Your classmates can now use your tests!
```

**Share with classmates:**

- Copy the `.http` file
- Send on WeChat
- They paste it in their project
- It just works!

### 4.9 Tips for Using REST Client

**Organize your tests:**

```http
### ============================================
### HEALTH CHECK
### ============================================

### Check if API is running
GET http://localhost:8080/actuator/health

### ============================================
### STUDENT CRUD OPERATIONS
### ============================================

### Get all students
GET http://localhost:8080/api/students

### Get one student
GET http://localhost:8080/api/students/1

### ============================================
### CREATE OPERATIONS
### ============================================

### Create student 1
POST http://localhost:8080/api/students
Content-Type: application/json

{
  "name": "Zhang Wei",
  "major": "CS"
}
```

**Keyboard Shortcuts:**

- `Ctrl+Alt+R` (Windows/Linux) or `Cmd+Alt+R` (Mac) - Send request
- `Ctrl+Alt+C` (Windows/Linux) or `Cmd+Alt+C` (Mac) - Cancel request

**Pro Tips:**

1. **Comment everything** with `###` for clarity
2. **Use variables** for URLs you repeat
3. **Order matters** - Put setup requests first
4. **Test error cases** - Try invalid IDs, empty data
5. **Commit `.http` files** to Git for team collaboration

### 4.10 Advantages of REST Client for Learning

**Why REST Client is perfect for students:**

✅ **See what you're sending** - Plain text, not hidden in UI
✅ **Understand HTTP** - You write the actual HTTP format
✅ **Git-friendly** - Share tests, commit to Gitee
✅ **No limits** - 100% free, no premium features
✅ **Simple** - Just text files, no complex interface
✅ **Fast** - No clicking through menus
✅ **Portable** - Works same on Windows, Mac, Linux
✅ **Learn by doing** - Writing requests teaches HTTP format

**Comparison:**

| Feature             | REST Client            | Thunder Client   | Postman          |
| ------------------- | ---------------------- | ---------------- | ---------------- |
| **Cost**            | ✅ Free                | ⚠️ Limited free  | ⚠️ Limited free  |
| **In VS Code**      | ✅ Yes                 | ✅ Yes           | ❌ No            |
| **Git-friendly**    | ✅ Yes                 | ❌ No            | ❌ No            |
| **Share tests**     | ✅ Easy (copy file)    | ⚠️ Export needed | ⚠️ Export needed |
| **Learning curve**  | ✅ Easy                | ⚠️ Medium        | ⚠️ Medium        |
| **See HTTP format** | ✅ Yes (you write it!) | ❌ Hidden        | ❌ Hidden        |

### 4.11 Common Mistakes with REST Client

**Mistake 1: Forgot `.http` extension**

❌ Wrong: `api-tests.txt`
✅ Correct: `api-tests.http`

**Mistake 2: No empty line before body**

❌ Wrong:

```http
POST http://localhost:8080/api/students
Content-Type: application/json
{"name": "Zhang Wei"}
```

✅ Correct:

```http
POST http://localhost:8080/api/students
Content-Type: application/json
← Empty line!
{
  "name": "Zhang Wei"
}
```

**Mistake 3: Method and URL on different lines**

❌ Wrong:

```http
POST
http://localhost:8080/api/students
```

✅ Correct:

```http
POST http://localhost:8080/api/students
```

**Mistake 4: Forgot Content-Type header**

❌ Wrong:

```http
POST http://localhost:8080/api/students

{"name": "Zhang Wei"}
```

✅ Correct:

```http
POST http://localhost:8080/api/students
Content-Type: application/json

{"name": "Zhang Wei"}
```

### 4.12 Troubleshooting REST Client

**"Send Request" doesn't appear:**

1. Check file extension is `.http` (not `.txt`)
2. Verify REST Client extension is installed
3. Reload VS Code: `Ctrl+Shift+P` → "Developer: Reload Window"

**"Connection refused" error:**

1. Make sure Spring Boot is running (`mvn spring-boot:run`)
2. Check the port (default is 8080)
3. Verify URL: `http://localhost:8080` (not `https`)

**404 Not Found:**

1. Check your URL path matches your controller
2. Verify Spring Boot started successfully
3. Check terminal for any errors

**Request hangs:**

1. Press `Ctrl+Alt+C` to cancel
2. Check if Spring Boot crashed
3. Restart Spring Boot application

---

## Summary: What You Learned

### Concepts

- ✅ What APIs are and why we need them
- ✅ How REST APIs work (URLs + HTTP methods)
- ✅ HTTP methods: GET, POST, PUT, DELETE
- ✅ HTTP status codes: 200, 201, 404, 500
- ✅ JSON format for data
- ✅ HTTP requests (request line, headers, body)
- ✅ HTTP responses (status line, headers, body)

### Tools

- ✅ Spring Boot = Java library for building web APIs easily
- ✅ Maven downloads Spring Boot (like any other library)
- ✅ REST Client = VS Code extension for testing APIs with `.http` files

### Skills Covered

- ✅ Understanding REST API architecture
- ✅ HTTP request/response structure
- ✅ Using annotations: @RestController, @GetMapping, etc.
- ✅ JSON data format
- ✅ Testing APIs with REST Client extension
- ✅ Creating `.http` test files
- ✅ Sharing API tests with Git

---

**Key Takeaway:** REST APIs are just a way to let programs ask for data and perform actions over the internet. Spring Boot makes this easy in Java, and REST Client makes testing easy right in VS Code with simple `.http` files!

🚀
