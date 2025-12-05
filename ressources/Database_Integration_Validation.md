# J08 - Database Integration & Validation

**Prerequisites:** J07 - REST API basics  
**What you'll learn:** Connect your API to a real database, validate data, handle errors professionally

---

## Learning Objectives

By the end of this lesson, you will be able to:

- ✅ Connect a Spring Boot application to a database (H2/MySQL)
- ✅ Create JPA entities with proper annotations
- ✅ Implement the Repository pattern
- ✅ Build a Service layer for business logic
- ✅ Validate incoming data automatically
- ✅ Handle exceptions professionally
- ✅ Use DTOs to separate API from database models

---

## Part 1: Database Setup & Configuration (15 minutes)

### 1.1 Database Choice for This Course

#### H2 Database (Recommended) ✅

- ✅ **No installation needed** - included with Spring Boot
- ✅ **No external services** - runs in memory
- ✅ **Perfect for learning** - instant setup
- ✅ **Works reliably in China** - no network dependencies
- ✅ **USE THIS for all exercises and final project**

#### MySQL (Optional - Advanced Only)

- ⚠️ Only if you want to practice with "real" database
- ⚠️ Requires local installation
- ⚠️ H2 is sufficient for this entire course
- ⚠️ Not recommended unless you have specific reason

**For this course: We use H2 for simplicity and reliability.**

### 1.2 H2 Database Configuration

**Add to `application.properties`:**

```properties
# Server Configuration
server.port=8080

# H2 Database Configuration
spring.datasource.url=jdbc:h2:mem:appdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# H2 Console (for viewing data in browser)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# JPA Configuration
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Actuator
management.endpoints.web.exposure.include=health,info
management.endpoint.health.show-details=always
```

**What each setting does:**

| Setting                          | Purpose                                        |
| -------------------------------- | ---------------------------------------------- |
| `jdbc:h2:mem:appdb`              | In-memory database named "appdb"               |
| `spring.h2.console.enabled=true` | Enable web UI to view data                     |
| `ddl-auto=create-drop`           | Create tables on startup, drop on shutdown     |
| `show-sql=true`                  | Print SQL queries in console (helps learning!) |
| `format_sql=true`                | Make SQL readable                              |

**Access H2 Console:**

- Start your app: `mvn spring-boot:run`
- Open browser: `http://localhost:8080/h2-console`
- Login with:
  - **JDBC URL:** `jdbc:h2:mem:appdb`
  - **Username:** `sa`
  - **Password:** (leave empty)

### 1.3 Understanding ddl-auto Options

| Value         | When to Use                 | What It Does                                                             |
| ------------- | --------------------------- | ------------------------------------------------------------------------ |
| `create-drop` | **Development/Learning** ✅ | Creates tables on startup, deletes on shutdown. Fresh start every time.  |
| `create`      | Testing                     | Creates tables on startup, keeps them on shutdown. Data lost on restart. |
| `update`      | Careful development         | Updates schema without deleting data. **Dangerous - can cause issues!**  |
| `validate`    | Production                  | Only checks if schema matches. No changes. Safest.                       |
| `none`        | Production                  | Does nothing. You manage schema manually.                                |

**⚠️ WARNING:** Never use `create`, `create-drop`, or `update` in production!

**For this course:** Always use `create-drop` - you get a fresh database every time you restart.

---

## Part 2: JPA Basics - Entities & Repository (20 minutes)

### 2.1 What is JPA?

**JPA (Java Persistence API)** is a specification for working with databases in Java.

**Hibernate** is the most popular implementation of JPA - it generates SQL for you!

**Spring Data JPA** makes it even easier by providing ready-made repository methods.

**The magic:** You write Java classes, JPA creates database tables automatically.

### 2.2 The Three-Layer Architecture

```
┌─────────────────────┐
│    Controller       │ ← Handles HTTP requests (GET, POST, PUT, DELETE)
│  (@RestController)  │    Returns JSON responses
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│     Service         │ ← Business logic (validation, calculations)
│    (@Service)       │    Throws exceptions when things go wrong
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│    Repository       │ ← Database operations (CRUD)
│  (@Repository)      │    Automatically generates SQL queries
└──────────┬──────────┘
           │
           ▼
       Database
       (H2/MySQL)
```

**Why this architecture?**

- **Separation of concerns**: Each layer has ONE job
- **Testable**: You can test each layer independently
- **Maintainable**: Changes in one layer don't break others
- **Professional**: This is industry standard

### 2.3 JPA Entity Annotations

An **Entity** is a Java class that maps to a database table.

```java
@Entity                              // Marks class as a database table
@Table(name = "students")            // Optional: specify table name
public class Student {

    @Id                              // Primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // Auto-increment
    private Long id;

    @Column(name = "student_name", nullable = false, length = 100)
    private String name;             // Maps to "student_name" column

    @Column(nullable = false, unique = true)
    private String email;            // Maps to "email" column

    private Integer age;             // Default column name = field name

    // Constructors, getters, setters...
}
```

**Important annotations:**

| Annotation             | Purpose                       | Example                                                 |
| ---------------------- | ----------------------------- | ------------------------------------------------------- |
| `@Entity`              | Mark class as table           | `@Entity`                                               |
| `@Table(name = "...")` | Specify table name (optional) | `@Table(name = "products")`                             |
| `@Id`                  | Primary key                   | `@Id`                                                   |
| `@GeneratedValue`      | Auto-increment ID             | `@GeneratedValue(strategy = GenerationType.IDENTITY)`   |
| `@Column`              | Customize column              | `@Column(nullable = false, length = 50, unique = true)` |

**When Hibernate sees this class, it creates this SQL:**

```sql
CREATE TABLE students (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    age INTEGER
);
```

### 2.4 Repository Interface

Spring Data JPA provides **automatic CRUD methods** - you just declare an interface!

```java
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    // JpaRepository provides these methods automatically:
    // - save(entity)           → INSERT or UPDATE
    // - findById(id)           → SELECT * WHERE id = ?
    // - findAll()              → SELECT * FROM table
    // - deleteById(id)         → DELETE WHERE id = ?
    // - count()                → SELECT COUNT(*) FROM table
    // - existsById(id)         → SELECT COUNT(*) WHERE id = ?

    // You can add custom query methods:
    // Spring generates SQL automatically based on method name!
    Optional<Student> findByEmail(String email);
    List<Student> findByName(String name);
    List<Student> findByAgeGreaterThan(Integer age);
    List<Student> findByAgeBetween(Integer minAge, Integer maxAge);
}
```

**Spring Data JPA magic:**

- Method name `findByEmail` → Generates: `SELECT * FROM students WHERE email = ?`
- Method name `findByAgeGreaterThan` → Generates: `SELECT * FROM students WHERE age > ?`
- No SQL code needed for simple queries!

**Pattern:** `findBy` + `PropertyName` + `Condition` = automatic query

### 2.5 Complete Entity Example

Here's a complete, production-ready Entity:

```java
package com.example.studentapi.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private Integer age;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructors
    public Student() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Student(String name, String email, Integer age) {
        this();
        this.name = name;
        this.email = email;
        this.age = age;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // JPA Lifecycle callback - automatically updates timestamp before update
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "Student{id=" + id + ", name='" + name + "', email='" + email +
               "', age=" + age + "}";
    }
}
```

**New annotation:**

- `@PreUpdate` - JPA automatically calls this method before updating the entity in database

**What you have now:**

- ✅ Entity that maps to database table
- ✅ Repository that provides CRUD methods automatically
- ✅ Automatic SQL query generation

**Next:** We'll add validation, service layer, and controllers!

---

## Part 3: Service Layer & Custom Exceptions (20 minutes)

### 3.1 Why Do We Need a Service Layer?

**Without Service layer - Controller talks directly to Repository:**

```java
@RestController
public class StudentController {
    private StudentRepository repository;  // ❌ Controller knows about database!

    @PostMapping("/students")
    public Student create(@RequestBody Student student) {
        return repository.save(student);  // ❌ No validation, no business logic!
    }
}
```

**Problems:**

- ❌ No place for business logic (duplicate checks, calculations)
- ❌ Controllers become bloated
- ❌ Can't reuse logic across different controllers
- ❌ Hard to test

**With Service layer:**

```java
@RestController
public class StudentController {
    private StudentService service;  // ✅ Controller uses Service

    @PostMapping("/students")
    public Student create(@RequestBody Student student) {
        return service.createStudent(student);  // ✅ Service handles logic
    }
}
```

### 3.2 Custom Exceptions First

**Before writing Service, we need custom exceptions.**

Create package: `exception/`

**ResourceNotFoundException.java:**

```java
package com.example.studentapi.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
```

**DuplicateResourceException.java:**

```java
package com.example.studentapi.exception;

public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
```

**Why custom exceptions?**

- ✅ Clear meaning (ResourceNotFoundException vs RuntimeException)
- ✅ Can handle different errors differently
- ✅ Professional code

### 3.3 Service Layer Implementation

Create package: `service/`

**StudentService.java:**

```java
package com.example.studentapi.service;

import com.example.studentapi.model.Student;
import com.example.studentapi.repository.StudentRepository;
import com.example.studentapi.exception.ResourceNotFoundException;
import com.example.studentapi.exception.DuplicateResourceException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;

    // Constructor injection (recommended)
    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    public Student getStudentById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Student not found with id: " + id));
    }

    public Student createStudent(Student student) {
        // Business logic: Check for duplicate email
        if (repository.findByEmail(student.getEmail()).isPresent()) {
            throw new DuplicateResourceException(
                "Student already exists with email: " + student.getEmail());
        }

        return repository.save(student);
    }

    public Student updateStudent(Long id, Student updatedStudent) {
        // First, check if student exists (throws exception if not found)
        Student existing = getStudentById(id);

        // Check if new email conflicts with another student
        if (!existing.getEmail().equals(updatedStudent.getEmail())) {
            repository.findByEmail(updatedStudent.getEmail())
                .ifPresent(student -> {
                    throw new DuplicateResourceException(
                        "Email already in use: " + updatedStudent.getEmail());
                });
        }

        // Update fields
        existing.setName(updatedStudent.getName());
        existing.setEmail(updatedStudent.getEmail());
        existing.setAge(updatedStudent.getAge());

        return repository.save(existing);
    }

    public void deleteStudent(Long id) {
        // Check if exists before deleting
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(
                "Student not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
```

**What this Service does:**

- ✅ Checks for duplicates before creating
- ✅ Throws meaningful exceptions
- ✅ Validates email uniqueness on update
- ✅ Checks existence before delete
- ✅ Contains ALL business logic

---

## Part 4: Controller & Validation (25 minutes)

### 4.1 Basic Controller

Create package: `controller/`

**StudentController.java:**

```java
package com.example.studentapi.controller;

import com.example.studentapi.model.Student;
import com.example.studentapi.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @GetMapping
    public List<Student> getAllStudents() {
        return service.getAllStudents();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getStudentById(id));
    }

    @PostMapping
    public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student) {
        Student created = service.createStudent(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody Student student) {
        Student updated = service.updateStudent(id, student);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        service.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}
```

**Now you have complete 3-layer architecture:**

```
Controller → Service → Repository → Database
```

**Note:** We added `@Valid` annotation to trigger validation on the Student entity. This will be important in the next section!

### 4.2 Why Validate Data?

**Without validation, users can send garbage:**

```json
{
  "name": "", // Empty name? Accepted!
  "email": "notanemail", // Invalid email? Accepted!
  "age": -5 // Negative age? Accepted!
}
```

**Result:** Bad data in database → bugs, crashes, angry users.

### 4.3 Bean Validation Annotations

Add validation annotations to your **Entity:**

```java
package com.example.studentapi.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Column(nullable = false, unique = true)
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @Column(nullable = false)
    @NotNull(message = "Age is required")
    @Min(value = 0, message = "Age must be positive")
    @Max(value = 150, message = "Age must be realistic")
    private Integer age;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructors, getters, setters, @PreUpdate, toString()...
}
```

**Common validation annotations:**

| Annotation        | Purpose                                     | Example                                  |
| ----------------- | ------------------------------------------- | ---------------------------------------- |
| `@NotNull`        | Field cannot be null                        | `@NotNull private String name;`          |
| `@NotBlank`       | String cannot be null, empty, or whitespace | `@NotBlank private String email;`        |
| `@NotEmpty`       | Collection/String cannot be empty           | `@NotEmpty private List<String> tags;`   |
| `@Size`           | String/Collection size                      | `@Size(min = 2, max = 50)`               |
| `@Min` / `@Max`   | Number range                                | `@Min(0) @Max(100)`                      |
| `@Email`          | Valid email format                          | `@Email private String email;`           |
| `@Pattern`        | Regex match                                 | `@Pattern(regexp = "[0-9]{10}")`         |
| `@Positive`       | Positive number                             | `@Positive private Integer price;`       |
| `@PositiveOrZero` | Positive or zero                            | `@PositiveOrZero private Integer stock;` |

### 4.4 How Validation Works

**Remember in Part 4.1, we added `@Valid` to our controller methods:**

```java
@PostMapping
public ResponseEntity<Student> createStudent(
        @Valid @RequestBody Student student) {  // ← @Valid triggers validation
    Student created = service.createStudent(student);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
}
```

**What `@Valid` does:**

1. **Before** controller method executes:

   - Spring checks all validation annotations on `Student`
   - If validation **fails**: Returns 400 Bad Request with error details
   - If validation **passes**: Continues to controller method

2. **No need for manual validation code** - Spring does it automatically!

### 4.5 Test Validation

**Valid request:**

```json
{
  "name": "Alice Johnson",
  "email": "alice@example.com",
  "age": 20
}
```

→ **201 Created** ✅

**Invalid request:**

```json
{
  "name": "A",
  "email": "notanemail",
  "age": -5
}
```

→ **400 Bad Request** ❌

**Default error response:**

```json
{
  "timestamp": "2025-11-16T10:30:00.000+00:00",
  "status": 400,
  "error": "Bad Request",
  "errors": [
    {
      "field": "name",
      "rejectedValue": "A",
      "message": "Name must be between 2 and 100 characters"
    },
    {
      "field": "email",
      "rejectedValue": "notanemail",
      "message": "Email must be valid"
    },
    {
      "field": "age",
      "rejectedValue": -5,
      "message": "Age must be positive"
    }
  ]
}
```

**This works, but we can make it better in Part 5!**

---

## Part 5: Professional Exception Handling (20 minutes)

## Part 3: Data Validation (20 minutes)

## Part 5: Professional Exception Handling (20 minutes)

### 5.1 Current State - Exceptions Work But Ugly

Right now, when errors occur:

**ResourceNotFoundException → 500 Internal Server Error** ❌

```json
{
  "timestamp": "2025-11-16T10:30:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "Student not found with id: 999",
  "path": "/api/students/999"
}
```

**DuplicateResourceException → 500 Internal Server Error** ❌

```json
{
  "timestamp": "2025-11-16T10:30:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "Email already exists: test@example.com"
}
```

**Problems:**

- ❌ Wrong status code (should be 404 and 409, not 500)
- ❌ Inconsistent error format
- ❌ Not professional

### 5.2 Create Error Response DTO

**ErrorResponse.java:**

```java
package com.example.studentapi.exception;

import java.time.LocalDateTime;
import java.util.Map;

public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String message;
    private String path;
    private Map<String, String> errors;  // For validation errors

    public ErrorResponse() {
        this.timestamp = LocalDateTime.now();
    }

    public ErrorResponse(int status, String message, String path) {
        this();
        this.status = status;
        this.message = message;
        this.path = path;
    }

    public ErrorResponse(int status, String message, String path,
                        Map<String, String> errors) {
        this(status, message, path);
        this.errors = errors;
    }

    // Getters and Setters
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public Map<String, String> getErrors() { return errors; }
    public void setErrors(Map<String, String> errors) { this.errors = errors; }
}
```

### 5.3 Global Exception Handler

**ONE class to handle ALL exceptions:**

```java
package com.example.studentapi.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice  // Makes this class handle exceptions for ALL controllers
public class GlobalExceptionHandler {

    // Handle validation errors (@Valid failures)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException ex,
            WebRequest request) {

        // Extract field errors
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String message = error.getDefaultMessage();
            errors.put(fieldName, message);
        });

        ErrorResponse response = new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            "Validation failed",
            request.getDescription(false).replace("uri=", ""),
            errors
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    // Handle resource not found
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
            ResourceNotFoundException ex,
            WebRequest request) {

        ErrorResponse response = new ErrorResponse(
            HttpStatus.NOT_FOUND.value(),
            ex.getMessage(),
            request.getDescription(false).replace("uri=", "")
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    // Handle duplicate resource
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateResource(
            DuplicateResourceException ex,
            WebRequest request) {

        ErrorResponse response = new ErrorResponse(
            HttpStatus.CONFLICT.value(),
            ex.getMessage(),
            request.getDescription(false).replace("uri=", "")
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    // Handle all other exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex,
            WebRequest request) {

        ErrorResponse response = new ErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "An unexpected error occurred: " + ex.getMessage(),
            request.getDescription(false).replace("uri=", "")
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
```

### 5.4 Now Errors Are Professional!

**ResourceNotFoundException → 404 Not Found** ✅

```json
{
  "timestamp": "2025-11-16T10:30:00",
  "status": 404,
  "message": "Student not found with id: 999",
  "path": "/api/students/999"
}
```

**DuplicateResourceException → 409 Conflict** ✅

```json
{
  "timestamp": "2025-11-16T10:30:00",
  "status": 409,
  "message": "Email already exists: test@example.com",
  "path": "/api/students"
}
```

**Validation Error → 400 Bad Request** ✅

```json
{
  "timestamp": "2025-11-16T10:30:00",
  "status": 400,
  "message": "Validation failed",
  "path": "/api/students",
  "errors": {
    "name": "Name must be between 2 and 100 characters",
    "email": "Email must be valid",
    "age": "Age must be positive"
  }
}
```

### 5.5 HTTP Status Codes Reference

| Status Code                   | When to Use            | Exception                         |
| ----------------------------- | ---------------------- | --------------------------------- |
| **200 OK**                    | Successful GET, PUT    | Normal success                    |
| **201 Created**               | Successful POST        | New resource created              |
| **204 No Content**            | Successful DELETE      | Resource deleted, no body         |
| **400 Bad Request**           | Validation failed      | `MethodArgumentNotValidException` |
| **404 Not Found**             | Resource doesn't exist | `ResourceNotFoundException`       |
| **409 Conflict**              | Duplicate resource     | `DuplicateResourceException`      |
| **500 Internal Server Error** | Unexpected error       | `Exception`                       |

---

## Part 6: DTO Pattern - Refactoring for Production (30 minutes)

## Part 4: Professional Exception Handling (20 minutes)

## Part 6: DTO Pattern - Refactoring for Production (30 minutes)

### 6.1 Problem with Current Code

**Right now, our API exposes Entity directly:**

```java
@PostMapping
public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student) {
    Student created = service.createStudent(student);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);  // Returns Student entity
}
```

**This works, but has serious problems:**

### 6.2 Why Exposing Entities is Dangerous

**Example: User entity with password**

```java
@Entity
public class User {
    @Id
    private Long id;
    private String email;
    private String password;      // ❌ DANGER!
    private String resetToken;    // ❌ DANGER!
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean deleted;      // ❌ Internal flag
}
```

**API Response exposes EVERYTHING:**

```json
{
  "id": 1,
  "email": "user@example.com",
  "password": "$2a$10$encrypted...", // ❌❌❌ PASSWORD EXPOSED!
  "resetToken": "abc123xyz", // ❌ Reset token exposed!
  "deleted": false, // ❌ Internal flag exposed!
  "createdAt": "2025-01-15T10:30:00",
  "updatedAt": "2025-01-16T14:20:00"
}
```

**Problems:**

- ❌ **Security breach** - passwords, tokens exposed
- ❌ **Too much information** - internal fields visible
- ❌ **API instability** - change Entity = break API
- ❌ **No flexibility** - can't have different validation for create vs update

### 6.3 Solution: DTO (Data Transfer Object)

**DTO = Simple object for transferring data between layers**

**Three types of DTOs:**

1. **Request DTO** - What client sends (with validation)
2. **Response DTO** - What API returns (only safe fields)
3. **Entity** - Database model (internal only, never exposed)

### 6.4 Create Request DTOs

Create package: `dto/`

**CreateStudentRequest.java** (for creating students):

```java
package com.example.studentapi.dto;

import jakarta.validation.constraints.*;

public class CreateStudentRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotNull(message = "Age is required")
    @Min(value = 0, message = "Age must be positive")
    @Max(value = 150, message = "Age must be realistic")
    private Integer age;

    // Constructors
    public CreateStudentRequest() {}

    public CreateStudentRequest(String name, String email, Integer age) {
        this.name = name;
        this.email = email;
        this.age = age;
    }

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
}
```

**UpdateStudentRequest.java** (for updating students):

```java
package com.example.studentapi.dto;

import jakarta.validation.constraints.*;

public class UpdateStudentRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100)
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    // Age is optional in update
    @Min(value = 0, message = "Age must be positive")
    @Max(value = 150)
    private Integer age;

    // Getters and Setters...
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
}
```

**Note:** UpdateStudentRequest has different validation - age uses `@Min` but not `@NotNull`, making it optional.

### 6.5 Create Response DTO

**StudentResponse.java** (what API returns):

```java
package com.example.studentapi.dto;

import java.time.LocalDateTime;

public class StudentResponse {
    private Long id;
    private String name;
    private String email;
    private Integer age;
    private LocalDateTime createdAt;

    // No updatedAt - internal field
    // No sensitive data

    // Constructors
    public StudentResponse() {}

    public StudentResponse(Long id, String name, String email,
                          Integer age, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.age = age;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
```

### 6.6 Update Entity - Remove Validation

**Student.java** (Entity - no validation annotations):

```java
package com.example.studentapi.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private Integer age;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructors
    public Student() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Student(String name, String email, Integer age) {
        this();
        this.name = name;
        this.email = email;
        this.age = age;
    }

    // Getters and Setters...
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "Student{id=" + id + ", name='" + name + "', email='" + email +
               "', age=" + age + "}";
    }
}
```

**Why remove validation from Entity?**

- ✅ Validation is on DTOs (API layer)
- ✅ Entity is for database only
- ✅ Separation of concerns

### 6.7 Refactor Service to Use DTOs

**StudentService.java** (refactored):

```java
package com.example.studentapi.service;

import com.example.studentapi.model.Student;
import com.example.studentapi.repository.StudentRepository;
import com.example.studentapi.dto.*;
import com.example.studentapi.exception.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<StudentResponse> getAllStudents() {
        return repository.findAll()
            .stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    public StudentResponse getStudentById(Long id) {
        Student student = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Student not found with id: " + id));
        return toResponse(student);
    }

    public StudentResponse createStudent(CreateStudentRequest request) {
        // Check for duplicate
        if (repository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateResourceException(
                "Student already exists with email: " + request.getEmail());
        }

        // Convert Request DTO to Entity
        Student student = new Student();
        student.setName(request.getName());
        student.setEmail(request.getEmail());
        student.setAge(request.getAge());

        Student saved = repository.save(student);

        // Convert Entity to Response DTO
        return toResponse(saved);
    }

    public StudentResponse updateStudent(Long id, UpdateStudentRequest request) {
        Student student = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Student not found with id: " + id));

        // Check email uniqueness if changing
        if (!student.getEmail().equals(request.getEmail())) {
            repository.findByEmail(request.getEmail())
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                        "Email already in use: " + request.getEmail());
                });
        }

        // Update entity from DTO
        student.setName(request.getName());
        student.setEmail(request.getEmail());
        if (request.getAge() != null) {  // Age is optional in update
            student.setAge(request.getAge());
        }

        Student updated = repository.save(student);
        return toResponse(updated);
    }

    public void deleteStudent(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(
                "Student not found with id: " + id);
        }
        repository.deleteById(id);
    }

    // Helper method: Entity → Response DTO
    private StudentResponse toResponse(Student student) {
        return new StudentResponse(
            student.getId(),
            student.getName(),
            student.getEmail(),
            student.getAge(),
            student.getCreatedAt()
        );
    }
}
```

**Key changes:**

- ✅ Methods now return `StudentResponse` (not `Student` entity)
- ✅ Methods accept Request DTOs (not `Student` entity)
- ✅ Helper method `toResponse()` converts Entity → Response DTO
- ✅ Age is optional in update

### 6.8 Refactor Controller to Use DTOs

**StudentController.java** (refactored):

```java
package com.example.studentapi.controller;

import com.example.studentapi.dto.*;
import com.example.studentapi.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @GetMapping
    public List<StudentResponse> getAllStudents() {
        return service.getAllStudents();
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> getStudentById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getStudentById(id));
    }

    @PostMapping
    public ResponseEntity<StudentResponse> createStudent(
            @Valid @RequestBody CreateStudentRequest request) {
        StudentResponse created = service.createStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentResponse> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStudentRequest request) {
        StudentResponse updated = service.updateStudent(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        service.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}
```

**Key changes:**

- ✅ Accepts Request DTOs (`CreateStudentRequest`, `UpdateStudentRequest`)
- ✅ Returns Response DTOs (`StudentResponse`)
- ✅ Never exposes `Student` entity

### 6.9 Final Architecture

```
Request (JSON)
    ↓
Controller - Receives CreateStudentRequest DTO
    ↓
Service - Converts DTO → Entity
    ↓
Repository - Saves Entity to database
    ↓
Service - Converts Entity → StudentResponse DTO
    ↓
Controller - Returns StudentResponse DTO
    ↓
Response (JSON) - Only safe fields
```

### 6.10 Benefits Achieved

✅ **Security** - No passwords, tokens, or internal fields exposed  
✅ **API Stability** - Change Entity without breaking API  
✅ **Flexibility** - Different validation for create vs update  
✅ **Clean API** - Only show what clients need  
✅ **Professional** - Industry standard pattern

### 6.11 Advanced: MapStruct (Optional)

**Manual mapping** (what we just did):

```java
private StudentResponse toResponse(Student student) {
    return new StudentResponse(
        student.getId(),
        student.getName(),
        student.getEmail(),
        student.getAge(),
        student.getCreatedAt()
    );
}
```

✅ Simple, clear  
❌ Boilerplate code

**MapStruct** (automatic mapping):

```java
@Mapper(componentModel = "spring")
public interface StudentMapper {
    StudentResponse toResponse(Student student);
    Student toEntity(CreateStudentRequest request);
}
```

✅ Generates mapping code automatically  
✅ Type-safe, fast  
❌ Requires additional dependency

**For this course:** Manual mapping is fine. MapStruct is an advanced topic for J09 or beyond.

---

## Part 7: MySQL Configuration (Optional - Skip Unless Needed) (10 minutes)

## Part 5: DTO Pattern (25 minutes)

### 5.1 Why Use DTOs?

**DTO (Data Transfer Object)** = A simple object for transferring data between layers.

**Problem without DTOs - exposing Entity directly:**

```java
@Entity
public class User {
    private Long id;
    private String email;
    private String password;        // ❌ DANGER: Password exposed in API!
    private String resetToken;      // ❌ DANGER: Internal token exposed!
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean deleted;        // ❌ Internal flag exposed!
    // ... 20 more fields
}

// Controller exposes EVERYTHING:
@GetMapping("/{id}")
public User getUser(@PathVariable Long id) {
    return userService.getUser(id);  // ❌ Returns ALL fields including password!
}
```

**Response includes sensitive data:**

```json
{
    "id": 1,
    "email": "user@example.com",
    "password": "$2a$10$encrypted...",  // ❌❌❌ PASSWORD IN RESPONSE!
    "resetToken": "abc123",             // ❌ Internal token exposed!
    "deleted": false,                   // ❌ Internal flag exposed!
    ...
}
```

**Solution with DTOs:**

```java
// Request DTO - what client sends to create user
public class CreateUserRequest {
    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 8)
    private String password;  // Only used for input, never returned

    // Only fields needed to CREATE a user
}

// Response DTO - what API returns to client
public class UserResponse {
    private Long id;
    private String email;
    private LocalDateTime createdAt;

    // NO password, NO internal fields!
}

// Entity - database model (internal only)
@Entity
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;
    private String password;      // Stored in DB, never exposed
    private String resetToken;    // Internal only
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean deleted;      // Internal only
}
```

### 5.2 DTO Benefits

✅ **Security**: Never expose sensitive fields (passwords, tokens)  
✅ **API Stability**: Change Entity without breaking API  
✅ **Validation**: Different validation rules for create vs update  
✅ **Clean API**: Only show what clients need  
✅ **Documentation**: DTOs = API contract

### 5.3 Complete DTO Example

**CreateStudentRequest.java** (what client sends):

```java
package com.example.studentapi.dto;

import jakarta.validation.constraints.*;

public class CreateStudentRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100)
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotNull(message = "Age is required")
    @Min(0)
    @Max(150)
    private Integer age;

    // Constructors
    public CreateStudentRequest() {}

    public CreateStudentRequest(String name, String email, Integer age) {
        this.name = name;
        this.email = email;
        this.age = age;
    }

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
}
```

**UpdateStudentRequest.java** (for updates - can have different validation):

```java
package com.example.studentapi.dto;

import jakarta.validation.constraints.*;

public class UpdateStudentRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100)
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotNull(message = "Age is required")
    @Min(0)
    @Max(150)
    private Integer age;

    // Same fields as Create, but could be different
    // For example: age could be optional in update

    // Getters and Setters...
}
```

**StudentResponse.java** (what API returns):

```java
package com.example.studentapi.dto;

import java.time.LocalDateTime;

public class StudentResponse {
    private Long id;
    private String name;
    private String email;
    private Integer age;
    private LocalDateTime createdAt;

    // Constructors
    public StudentResponse() {}

    public StudentResponse(Long id, String name, String email,
                          Integer age, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.age = age;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
```

**Student.java** (Entity - internal only):

```java
package com.example.studentapi.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private Integer age;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructors
    public Student() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters...

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
```

### 5.4 Controller with DTOs

```java
@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @GetMapping
    public List<StudentResponse> getAllStudents() {
        return service.getAllStudents();
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> getStudentById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getStudentById(id));
    }

    @PostMapping
    public ResponseEntity<StudentResponse> createStudent(
            @Valid @RequestBody CreateStudentRequest request) {
        StudentResponse created = service.createStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentResponse> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStudentRequest request) {
        StudentResponse updated = service.updateStudent(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        service.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}
```

### 5.5 Service with DTO Mapping

```java
@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<StudentResponse> getAllStudents() {
        return repository.findAll()
            .stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    public StudentResponse getStudentById(Long id) {
        Student student = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Student not found with id: " + id));
        return toResponse(student);
    }

    public StudentResponse createStudent(CreateStudentRequest request) {
        // Check for duplicates
        if (repository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateResourceException(
                "Student already exists with email: " + request.getEmail());
        }

        // Convert Request DTO to Entity
        Student student = new Student();
        student.setName(request.getName());
        student.setEmail(request.getEmail());
        student.setAge(request.getAge());

        Student saved = repository.save(student);

        // Convert Entity to Response DTO
        return toResponse(saved);
    }

    public StudentResponse updateStudent(Long id, UpdateStudentRequest request) {
        Student student = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Student not found with id: " + id));

        // Check email uniqueness (if changing email)
        if (!student.getEmail().equals(request.getEmail())) {
            repository.findByEmail(request.getEmail())
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                        "Email already in use: " + request.getEmail());
                });
        }

        // Update entity
        student.setName(request.getName());
        student.setEmail(request.getEmail());
        student.setAge(request.getAge());

        Student updated = repository.save(student);
        return toResponse(updated);
    }

    public void deleteStudent(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(
                "Student not found with id: " + id);
        }
        repository.deleteById(id);
    }

    // Helper method: Entity → Response DTO
    private StudentResponse toResponse(Student student) {
        return new StudentResponse(
            student.getId(),
            student.getName(),
            student.getEmail(),
            student.getAge(),
            student.getCreatedAt()
        );
    }
}
```

### 5.6 DTO Mapping - Advanced Options

**Manual mapping** (what we just did):

- ✅ Simple, clear, no dependencies
- ❌ Boilerplate code for each mapping

**MapStruct** (professional tool):

```java
@Mapper(componentModel = "spring")
public interface StudentMapper {
    StudentResponse toResponse(Student student);
    Student toEntity(CreateStudentRequest request);
}
```

- ✅ Generates mapping code automatically
- ✅ Type-safe, fast
- ❌ Requires additional dependency

**For this course:** Manual mapping is fine. MapStruct is optional advanced topic.

---

## Part 6: MySQL Configuration (Optional) (10 minutes)

## Part 7: MySQL Configuration (Optional - Skip Unless Needed) (10 minutes)

**⚠️ IMPORTANT:** H2 is sufficient for this entire course. Only read this if you specifically want to use MySQL.

### 7.1 Why MySQL?

**When to use MySQL:**

- You want to practice with a "real" production database
- You need data to persist after app restarts
- You're preparing for deployment

**When to stick with H2:**

- Learning (H2 is perfect for this!)
- Quick prototyping
- Testing
- **THIS ENTIRE COURSE** ✅

### 7.2 MySQL Setup (If You Really Want It)

**Install MySQL locally:**

**Windows:**

- Download XAMPP: https://www.apachefriends.org/
- Or MySQL Installer: https://dev.mysql.com/downloads/installer/

**Mac:**

```bash
brew install mysql
brew services start mysql
```

**Linux:**

```bash
sudo apt update
sudo apt install mysql-server
sudo systemctl start mysql
```

### 7.3 Create Database

```sql
-- Login to MySQL
mysql -u root -p

-- Create database
CREATE DATABASE studentdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Create user (optional)
CREATE USER 'studentapp'@'localhost' IDENTIFIED BY 'password123';
GRANT ALL PRIVILEGES ON studentdb.* TO 'studentapp'@'localhost';
FLUSH PRIVILEGES;
```

### 7.4 MySQL Configuration

Add MySQL dependency to `pom.xml`:

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

Update `application.properties`:

```properties
# MySQL Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/studentdb?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA Configuration for MySQL
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
spring.jpa.properties.hibernate.format_sql=true
```

**⚠️ For production:** Change `ddl-auto=update` to `validate` and manage schema with migrations (Flyway/Liquibase).

### 7.5 Switching Between H2 and MySQL

**Pro tip:** Use Spring Profiles

**application-dev.properties** (H2 for development):

```properties
spring.datasource.url=jdbc:h2:mem:appdb
spring.jpa.hibernate.ddl-auto=create-drop
```

**application-prod.properties** (MySQL for production):

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/studentdb
spring.jpa.hibernate.ddl-auto=validate
```

Run with profile:

```bash
# Development (H2)
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Production (MySQL)
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

---

## Summary

### What You Learned - Step by Step

**Part 1: Database Setup**

- H2 database configuration
- `application.properties` setup
- H2 Console access
- `ddl-auto` options and warnings

**Part 2: JPA Basics**

- `@Entity`, `@Id`, `@GeneratedValue`, `@Column`
- Repository interface with automatic CRUD methods
- Custom query methods with naming conventions
- Complete Entity with timestamps

**Part 3: Service Layer & Exceptions**

- Why Service layer is needed
- Custom exceptions (`ResourceNotFoundException`, `DuplicateResourceException`)
- Service implementation with business logic
- Proper exception handling

**Part 4: Controller & Validation**

- Basic Controller with CRUD endpoints
- Bean Validation annotations (`@NotBlank`, `@Email`, `@Size`, etc.)
- `@Valid` annotation to trigger validation
- Three-layer architecture complete

**Part 5: Professional Exception Handling**

- `ErrorResponse` DTO for consistent errors
- `@RestControllerAdvice` with `@ExceptionHandler`
- Proper HTTP status codes (404, 409, 400, 500)
- Professional error responses

**Part 6: DTO Pattern (Refactoring)**

- Why exposing Entity is dangerous
- Request DTOs for input (with validation)
- Response DTOs for output (safe fields only)
- Refactoring Service and Controller to use DTOs
- Complete separation of concerns

**Part 7: MySQL (Optional)**

- MySQL installation and setup
- Spring Profiles for environment switching
- Production considerations

### Architecture Summary

**Final Architecture:**

```
Request (CreateStudentRequest DTO)
    ↓
Controller - Validates with @Valid
    ↓
Service - Business logic + Exception handling
    ↓
Repository - JPA database operations
    ↓
Database (H2 or MySQL)
    ↓
Repository - Returns Entity
    ↓
Service - Converts to StudentResponse DTO
    ↓
Controller - Returns Response DTO
    ↓
Response (StudentResponse DTO)
```

**Layer Responsibilities:**

- **Controller**: HTTP endpoints, validation trigger, DTO handling
- **Service**: Business logic, exception throwing, Entity ↔ DTO conversion
- **Repository**: Database CRUD operations (automatic with JPA)
- **Entity**: Database model (internal only)
- **DTOs**: API contract (Request/Response)

### Key Takeaways

✅ **H2 is perfect for learning** - no external setup needed  
✅ **Three-layer architecture** - Controller → Service → Repository  
✅ **Always validate user input** - use `@Valid` with Bean Validation  
✅ **Use custom exceptions** - not generic `RuntimeException`  
✅ **Handle exceptions professionally** - `@RestControllerAdvice`  
✅ **Never expose Entity in API** - always use DTOs  
✅ **Separate concerns** - Validation on DTOs, not Entities  
✅ **Proper HTTP status codes** - 200, 201, 400, 404, 409, 500

### Code Evolution

**Started with:** Entity exposed directly → Works but dangerous

**Evolved to:** DTOs for API, Entity for database → Professional and secure

This is the **industry standard approach**.

---

## Next Steps

Now you're ready for:

- **Exercise 0:** Simple Student API (verify your setup works)
- **Exercise 1:** Complete Product Catalog API (all concepts combined)
- **J09:** Clean Code & Professional Practices
- **Final Project:** Restaurant Reservation API

---

## Quick Reference

### Complete Example

```java
// 1. Entity (Database model - internal only)
@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private Integer age;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Constructors, getters, setters...
}

// 2. Repository (Database operations)
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByEmail(String email);
}

// 3. Request DTO (What client sends)
public class CreateStudentRequest {
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100)
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotNull
    @Min(0)
    @Max(150)
    private Integer age;

    // Getters, setters...
}

// 4. Response DTO (What API returns)
public class StudentResponse {
    private Long id;
    private String name;
    private String email;
    private Integer age;
    private LocalDateTime createdAt;

    // Constructors, getters, setters...
}

// 5. Custom Exception
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

// 6. Service (Business logic)
@Service
public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public StudentResponse createStudent(CreateStudentRequest request) {
        // Business logic
        if (repository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateResourceException("Email exists");
        }

        // DTO → Entity
        Student student = new Student();
        student.setName(request.getName());
        student.setEmail(request.getEmail());
        student.setAge(request.getAge());

        Student saved = repository.save(student);

        // Entity → DTO
        return toResponse(saved);
    }

    public StudentResponse getById(Long id) {
        Student student = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Not found: " + id));
        return toResponse(student);
    }

    private StudentResponse toResponse(Student student) {
        return new StudentResponse(
            student.getId(),
            student.getName(),
            student.getEmail(),
            student.getAge(),
            student.getCreatedAt()
        );
    }
}

// 7. Controller (HTTP endpoints)
@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<StudentResponse> create(
            @Valid @RequestBody CreateStudentRequest request) {
        StudentResponse created = service.createStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }
}

// 8. Error Response DTO
public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String message;
    private String path;
    private Map<String, String> errors;

    // Constructors, getters, setters...
}

// 9. Global Exception Handler
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            ResourceNotFoundException ex, WebRequest request) {
        ErrorResponse error = new ErrorResponse(
            HttpStatus.NOT_FOUND.value(),
            ex.getMessage(),
            request.getDescription(false).replace("uri=", "")
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException ex, WebRequest request) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String field = ((FieldError) error).getField();
            String msg = error.getDefaultMessage();
            errors.put(field, msg);
        });

        ErrorResponse error = new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            "Validation failed",
            request.getDescription(false).replace("uri=", ""),
            errors
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
}
```

### Configuration Quick Reference

**application.properties (H2):**

```properties
# Server
server.port=8080

# H2 Database
spring.datasource.url=jdbc:h2:mem:appdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# H2 Console
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# JPA
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Actuator
management.endpoints.web.exposure.include=health,info
management.endpoint.health.show-details=always
```

**application.properties (MySQL - Optional):**

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/studentdb
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

Good luck with the exercises! 🚀
