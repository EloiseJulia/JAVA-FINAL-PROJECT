Clean Code & Professional Practices
Course: Java Programming
Duration: 1h lecture + 1h lab
Level: Intermediate (students know Python and C++)
Goal: Write production-ready, maintainable code for the final project

🎯 Learning Objectives
By the end of this session, you will be able to:

✅ Write clean, readable, and maintainable code
✅ Handle exceptions professionally in REST APIs
✅ Use the DTO pattern correctly to separate concerns
✅ Write basic unit tests
✅ Apply logging appropriately
✅ Prepare for the final project evaluation criteria
⚠️ Why This Matters for Your Final Project
A significant portion of your grade in your final project depends on:

Clean Code & Architecture
Exception Handling
DTO Pattern
Tests & Quality
This is NOT optional! A working API with messy code will lose many points.

📚 Part 1: Clean Code Principles (15 minutes)
1.1 What is Clean Code?
"Clean code is code that is easy to understand and easy to change."
— Robert C. Martin (Uncle Bob)

Characteristics:

Self-explanatory (comments only when necessary to explain WHY, not WHAT)
Easy to read (like a well-written story)
Easy to modify (without breaking everything)
Easy to test
1.2 Naming Conventions
❌ BAD Examples:

public class d {
    private int x;

    public void p(int n) {
        // What does this do?
        for(int i = 0; i < n; i++) {
            System.out.println(x);
        }
    }
}
✅ GOOD Examples:

public class ProductService {
    private int defaultStock;

    public void printStockLevel(int numberOfTimes) {
        for (int i = 0; i < numberOfTimes; i++) {
            System.out.println(defaultStock);
        }
    }
}
Naming Rules:

Element	Convention	Example
Classes	PascalCase (noun)	ProductService, UserRepository, OrderController
Methods	camelCase (verb)	findById(), createOrder(), isAvailable(), calculateTotal()
Variables	camelCase (noun)	userName, totalPrice, isConfirmed
Constants	UPPER_SNAKE_CASE	MAX_CAPACITY, DEFAULT_TIMEOUT
Packages	lowercase	com.library.service, com.store.controller
Pro Tips:

Use full words, not abbreviations: customer not cust
Boolean variables: start with is, has, can: isActive, hasPermission, canDelete
Collections: use plural: products, users, orders, books
Avoid generic names: data, info, manager, handler
1.3 Methods Should Be Short
Rule of thumb: Keep methods under 20 lines (ideally 5-15 lines)

❌ BAD: Long Method (80+ lines)

@PostMapping("/books/borrow")
public ResponseEntity<Loan> borrowBook(@RequestBody BorrowRequest request) {
    // Validate request
    if (request.getUserId() == null) {
        throw new IllegalArgumentException("User ID is required");
    }
    if (request.getBookId() == null) {
        throw new IllegalArgumentException("Book ID is required");
    }

    // Find user
    User user = userRepository.findById(request.getUserId())
        .orElseThrow(() -> new NotFoundException("User not found"));

    // Check if user account is active
    if (!user.isActive()) {
        throw new IllegalArgumentException("User account is not active");
    }

    // Check if user has overdue books
    List<Loan> overdueLoans = loanRepository.findOverdueByUserId(user.getId());
    if (!overdueLoans.isEmpty()) {
        throw new IllegalArgumentException("User has overdue books");
    }

    // Check loan limit
    List<Loan> activeLoans = loanRepository.findActiveByUserId(user.getId());
    if (activeLoans.size() >= 5) {
        throw new IllegalArgumentException("User has reached maximum loan limit");
    }

    // ... 50 more lines of validation, business logic, database operations ...

    // Save and return
    Loan saved = loanRepository.save(loan);
    return ResponseEntity.ok(saved);
}
This method is doing too many things: validation, finding entities, checking business rules, creating objects, updating database. It's hard to read, test, and maintain!

✅ GOOD: Extracted Methods

@PostMapping("/books/borrow")
public ResponseEntity<LoanResponse> borrowBook(
    @Valid @RequestBody BorrowRequest request) {

    Loan loan = loanService.borrowBook(request);
    LoanResponse response = mapToResponse(loan);

    return ResponseEntity.status(HttpStatus.CREATED).body(response);
}

// In LoanService:
public Loan borrowBook(BorrowRequest request) {
    User user = findAndValidateUser(request.getUserId());
    Book book = findAndValidateBook(request.getBookId());
    checkLoanEligibility(user);

    return createLoan(user, book);
}

private User findAndValidateUser(Long userId) {
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new UserNotFoundException(userId));

    if (!user.isActive()) {
        throw new InactiveUserException("User account is not active");
    }
    return user;
}

private void checkLoanEligibility(User user) {
    List<Loan> overdueLoans = loanRepository.findOverdueByUserId(user.getId());
    if (!overdueLoans.isEmpty()) {
        throw new OverdueBooksException("User has overdue books");
    }

    List<Loan> activeLoans = loanRepository.findActiveByUserId(user.getId());
    if (activeLoans.size() >= 5) {
        throw new LoanLimitExceededException("Maximum loan limit reached");
    }
}

private Book findAndValidateBook(Long bookId) {
    Book book = bookRepository.findById(bookId)
        .orElseThrow(() -> new BookNotFoundException(bookId));

    if (!book.isAvailable()) {
        throw new BookNotAvailableException("Book is currently unavailable");
    }
    return book;
}
Benefits of short methods:

Easy to understand at a glance
Easy to test individually
Easy to reuse
Easy to debug
1.4 Single Responsibility Principle (SRP)
Each class/method should do ONE thing and do it well.

❌ BAD: God Class

@Service
public class OrderService {

    // Too many responsibilities!
    public void createOrder() { }
    public void sendConfirmationEmail() { }
    public void calculateShipping() { }
    public void processPayment() { }
    public void updateInventory() { }
    public void generateInvoice() { }
    public void notifyWarehouse() { }
}
✅ GOOD: Separate Responsibilities

@Service
public class OrderService {
    private final EmailService emailService;
    private final ShippingService shippingService;
    private final PaymentService paymentService;

    public Order createOrder(OrderRequest request) {
        // Only handles order creation logic
        Order order = buildOrder(request);
        Order saved = orderRepository.save(order);

        emailService.sendConfirmation(saved);  // Delegate to EmailService
        return saved;
    }
}

@Service
public class EmailService {
    public void sendConfirmation(Order order) {
        // Only handles email sending
    }
}

@Service
public class ShippingService {
    public BigDecimal calculateShippingCost(Order order) {
        // Only handles shipping calculation
    }
}
1.5 DRY: Don't Repeat Yourself
If you copy-paste code, you're doing it wrong!

❌ BAD: Repeated Code

public class StoreController {

    @GetMapping("/products/{id}")
    public ResponseEntity<Product> getById(@PathVariable Long id) {
        Optional<Product> product = productRepository.findById(id);
        if (product.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }
        return ResponseEntity.ok(product.get());
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        Optional<Order> order = orderRepository.findById(id);
        if (order.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }
        return ResponseEntity.ok(order.get());
    }

    @GetMapping("/customers/{id}")
    public ResponseEntity<Customer> getCustomerById(@PathVariable Long id) {
        Optional<Customer> customer = customerRepository.findById(id);
        if (customer.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found");
        }
        return ResponseEntity.ok(customer.get());
    }
}
✅ GOOD: Extract Common Logic

// Create a custom exception (see Part 2)
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resourceName, Long id) {
        super(String.format("%s with id %d not found", resourceName, id));
    }
}

// Use it everywhere
public class ProductService {
    public Product findById(Long id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product", id));
    }
}

public class OrderService {
    public Order findById(Long id) {
        return orderRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order", id));
    }
}
1.6 Comments: When and When Not
Good code is self-documenting. Comments are for explaining WHY, not WHAT.

⚠️ CRITICAL: ALL comments MUST be in English, never in Chinese!
You will lose points if comments are in Chinese. This is a professional requirement.

❌ BAD Comments:

// This method creates an order
public Order createOrder(OrderRequest request) {
    // Get the customer
    Customer customer = customerRepository.findById(request.getCustomerId()).get();

    // Check if products are available
    if (areProductsAvailable(request.getProducts())) {
        // Create new order
        Order order = new Order();
        // Set the customer
        order.setCustomer(customer);
        // Return the order
        return order;
    }
    return null;
}
✅ GOOD: Self-Documenting + Strategic Comments

public Order createOrder(OrderRequest request) {
    Customer customer = findCustomer(request.getCustomerId());
    validateProductAvailability(request);

    // We apply 10% discount for orders over $100 (marketing campaign requirement)
    BigDecimal totalPrice = calculateTotal(request.getProducts());
    BigDecimal finalPrice = totalPrice.compareTo(new BigDecimal("100")) > 0
        ? totalPrice.multiply(new BigDecimal("0.90"))
        : totalPrice;

    return saveOrder(customer, request.getProducts(), finalPrice);
}
When to comment:

✅ Complex business logic: "Why are we doing this?"
✅ Workarounds: "This fixes bug #1234"
✅ TODOs: // TODO: Add email notification
✅ Algorithm explanations (if complex)
When NOT to comment:

❌ Obvious code: // increment i
❌ Bad code: Fix the code instead!
❌ Commented-out code: Delete it (you have Git!)
❌ Chinese comments: Use English only!
1.7 Avoid Magic Numbers
Magic numbers are hard-coded values without explanation. They make code cryptic and hard to maintain.

❌ BAD: Magic Numbers Everywhere

public class OrderService {

    public boolean canPlaceOrder(User user, Order order) {
        if (user.getAge() < 18) {
            return false;
        }

        if (order.getItems().size() > 10) {
            return false;
        }

        if (order.getTotal() > 5000) {
            return false;
        }

        return true;
    }

    public double calculateDiscount(double price, int quantity) {
        if (quantity >= 5) {
            return price * 0.10;
        } else if (quantity >= 3) {
            return price * 0.05;
        }
        return 0;
    }
}
Questions: Why 18? Why 10? Why 5000? Why 0.10? These numbers have no meaning!

✅ GOOD: Named Constants

public class OrderService {

    // Business rules are now clear and documented
    private static final int MINIMUM_AGE_TO_ORDER = 18;
    private static final int MAX_ITEMS_PER_ORDER = 10;
    private static final double MAX_ORDER_AMOUNT = 5000.0;

    private static final int BULK_DISCOUNT_THRESHOLD = 5;
    private static final int STANDARD_DISCOUNT_THRESHOLD = 3;
    private static final double BULK_DISCOUNT_RATE = 0.10;
    private static final double STANDARD_DISCOUNT_RATE = 0.05;

    public boolean canPlaceOrder(User user, Order order) {
        if (user.getAge() < MINIMUM_AGE_TO_ORDER) {
            return false;
        }

        if (order.getItems().size() > MAX_ITEMS_PER_ORDER) {
            return false;
        }

        if (order.getTotal() > MAX_ORDER_AMOUNT) {
            return false;
        }

        return true;
    }

    public double calculateDiscount(double price, int quantity) {
        if (quantity >= BULK_DISCOUNT_THRESHOLD) {
            return price * BULK_DISCOUNT_RATE;
        } else if (quantity >= STANDARD_DISCOUNT_THRESHOLD) {
            return price * STANDARD_DISCOUNT_RATE;
        }
        return 0;
    }
}
Exceptions - When numbers are OK without constants:

// Mathematical constants (universally known)
double area = Math.PI * radius * radius;  // OK - PI is well-known

// Obvious conversions
int seconds = minutes * 60;  // OK - 60 seconds in a minute is universal

// Array indices in simple loops
for (int i = 0; i < array.length; i++) {  // OK - standard loop pattern
    System.out.println(array[i]);
}

// Simple counters
int count = 0;  // OK - obvious meaning
count++;
Benefits of avoiding magic numbers:

✅ Self-documenting code
✅ Easy to change business rules (modify constant in one place)
✅ Clear intent - no guessing what numbers mean
✅ Easier to test (use the same constants in tests)
⚠️ Important: Magic numbers will be considered in your Clean Code evaluation!

🚨 Part 2: Exception Handling (15 minutes)
2.1 Why Professional Exception Handling Matters
In your final exam, this is worth 10 points!

Poor exception handling:

Generic 500 errors
Cryptic messages
Stack traces exposed to users
No differentiation between errors
Professional exception handling:

Specific HTTP status codes (404, 400, 409, etc.)
Clear error messages
Consistent error response format
No sensitive information leaked
2.2 Custom Exceptions
Step 1: Create specific exceptions

// Base exception
public class BlogException extends RuntimeException {
    public BlogException(String message) {
        super(message);
    }
}

// Specific exceptions
public class PostNotFoundException extends BlogException {
    public PostNotFoundException(Long id) {
        super("Blog post with id " + id + " not found");
    }
}

public class UnauthorizedAccessException extends BlogException {
    public UnauthorizedAccessException(String message) {
        super(message);
    }
}

public class InvalidPostException extends BlogException {
    public InvalidPostException(String message) {
        super(message);
    }
}

public class DuplicateSlugException extends BlogException {
    public DuplicateSlugException(String slug) {
        super("A post with slug '" + slug + "' already exists");
    }
}
Pro tip: Create a hierarchy of exceptions based on your domain logic.

2.3 Standardized Error Response
Create a consistent error format:

public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;

    // Constructors
    public ErrorResponse(int status, String error, String message, String path) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    // Getters/Setters
}
Example JSON response:

{
  "timestamp": "2025-11-18T14:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Blog post with id 123 not found",
  "path": "/api/posts/123"
}
2.4 Global Exception Handler
Use @RestControllerAdvice to handle all exceptions in one place:

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PostNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlePostNotFound(
        PostNotFoundException ex,
        HttpServletRequest request) {

        ErrorResponse error = new ErrorResponse(
            HttpStatus.NOT_FOUND.value(),
            "Not Found",
            ex.getMessage(),
            request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(DuplicateSlugException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateSlug(
        DuplicateSlugException ex,
        HttpServletRequest request) {

        ErrorResponse error = new ErrorResponse(
            HttpStatus.CONFLICT.value(),
            "Conflict",
            ex.getMessage(),
            request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(InvalidPostException.class)
    public ResponseEntity<ErrorResponse> handleInvalidPost(
        InvalidPostException ex,
        HttpServletRequest request) {

        ErrorResponse error = new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            "Bad Request",
            ex.getMessage(),
            request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    // Handle validation errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
        MethodArgumentNotValidException ex,
        HttpServletRequest request) {

        String errorMessage = ex.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .collect(Collectors.joining(", "));

        ErrorResponse error = new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            "Validation Failed",
            errorMessage,
            request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    // Catch-all for unexpected errors
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
        Exception ex,
        HttpServletRequest request) {

        ErrorResponse error = new ErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "Internal Server Error",
            "An unexpected error occurred",
            request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
2.5 HTTP Status Codes Quick Reference
Code	Meaning	When to Use
200	OK	Successful GET, PUT, PATCH
201	Created	Successful POST (resource created)
204	No Content	Successful DELETE
400	Bad Request	Invalid input, validation errors
401	Unauthorized	Missing or invalid authentication
403	Forbidden	Authenticated but not authorized
404	Not Found	Resource doesn't exist
409	Conflict	Resource conflict (duplicate, already booked)
500	Internal Server Error	Unexpected server error
For your project:

PostNotFoundException → 404
InvalidPostException → 400
DuplicateSlugException → 409
UnauthorizedAccessException → 403
📦 Part 3: DTO Pattern (15 minutes)
3.1 Why Use DTOs?
DTO = Data Transfer Object

Problem: Directly exposing entities is dangerous!

❌ BAD: Exposing @Entity directly

@RestController
@RequestMapping("/api/users")
public class UserController {

    @GetMapping("/{id}")
    public User getUser(@PathVariable Long id) {
        return userService.findById(id);
    }
}

// Response exposes EVERYTHING:
{
  "id": 1,
  "email": "john@example.com",
  "password": "$2a$10$hashed...",  // ⚠️ SECURITY RISK!
  "reservations": [...],           // ⚠️ Circular reference!
  "createdAt": "2025-01-01T00:00:00",
  "updatedAt": "2025-11-18T14:30:00"
}
Issues:

Security: Password hash exposed
Performance: Loading unnecessary relationships
Coupling: API structure tied to database structure
Circular references: JSON serialization errors
Over-fetching: Client gets data they don't need
3.2 Request DTOs
Use for incoming data (POST, PUT):

public class CreatePostRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title cannot exceed 200 characters")
    private String title;

    @NotBlank(message = "Content is required")
    @Size(min = 50, message = "Content must be at least 50 characters")
    private String content;

    @Pattern(regexp = "^[a-z0-9-]+$", message = "Slug must contain only lowercase letters, numbers, and hyphens")
    private String slug;

    @NotNull(message = "Author ID is required")
    private Long authorId;

    private List<String> tags;

    // Getters/Setters
}
Usage in controller:

@PostMapping("/posts")
public ResponseEntity<PostResponse> createPost(
    @Valid @RequestBody CreatePostRequest request) {

    Post post = postService.create(request);
    PostResponse response = mapToResponse(post);

    return ResponseEntity.status(HttpStatus.CREATED).body(response);
}
3.3 Response DTOs
Use for outgoing data (GET responses):

public class PostResponse {
    private Long id;
    private String title;
    private String content;
    private String slug;
    private String authorName;
    private List<String> tags;
    private int viewCount;
    private LocalDateTime publishedAt;
    private LocalDateTime updatedAt;

    // Constructor, Getters/Setters
}

public class AuthorSummaryResponse {
    private Long id;
    private String name;
    private String bio;
    private int totalPosts;
    private int totalViews;

    // No sensitive data, no relationships
}
Clean JSON response:

{
  "id": 1,
  "title": "Getting Started with Spring Boot",
  "content": "Spring Boot makes it easy to create...",
  "slug": "getting-started-spring-boot",
  "authorName": "Jane Developer",
  "tags": ["java", "spring", "tutorial"],
  "viewCount": 1523,
  "publishedAt": "2025-11-15T10:00:00",
  "updatedAt": "2025-11-18T14:30:00"
}
3.4 Mapping: Entity ↔ DTO
Option 1: Manual Mapping (Simple)

@Service
public class PostService {

    public PostResponse toResponse(Post post) {
        PostResponse response = new PostResponse();
        response.setId(post.getId());
        response.setTitle(post.getTitle());
        response.setContent(post.getContent());
        response.setSlug(post.getSlug());
        response.setAuthorName(post.getAuthor().getName());
        response.setTags(post.getTags());
        response.setViewCount(post.getViewCount());
        response.setPublishedAt(post.getPublishedAt());
        response.setUpdatedAt(post.getUpdatedAt());
        return response;
    }

    public Post fromRequest(CreatePostRequest request) {
        Post post = new Post();
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setSlug(request.getSlug());
        post.setTags(request.getTags());
        // Set author separately after fetching from DB
        return post;
    }
}
Option 2: MapStruct (Advanced - Optional)

If you want to use MapStruct, add this to your pom.xml:

<dependency>
    <groupId>org.mapstruct</groupId>
    <artifactId>mapstruct</artifactId>
    <version>1.5.5.Final</version>
</dependency>
<dependency>
    <groupId>org.mapstruct</groupId>
    <artifactId>mapstruct-processor</artifactId>
    <version>1.5.5.Final</version>
    <scope>provided</scope>
</dependency>
Then create a mapper interface:

@Mapper(componentModel = "spring")
public interface PostMapper {

    @Mapping(source = "author.name", target = "authorName")
    PostResponse toResponse(Post post);

    List<PostResponse> toResponseList(List<Post> posts);
}
Note: For your final project, manual mapping (Option 1) is sufficient and recommended.

3.5 Controller Best Practices with DTOs
✅ GOOD: Clean separation

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> getById(@PathVariable Long id) {
        PostResponse response = postService.findByIdAsResponse(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<PostResponse> create(
        @Valid @RequestBody CreatePostRequest request) {

        PostResponse response = postService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PostResponse> update(
        @PathVariable Long id,
        @Valid @RequestBody UpdatePostRequest request) {

        PostResponse response = postService.update(id, request);
        return ResponseEntity.ok(response);
    }
}
Key points:

✅ Controller only deals with DTOs
✅ Service layer handles Entity ↔ DTO conversion
✅ @Valid triggers validation on request DTOs
✅ No @Entity annotations in controller
⚠️ Common DTO Mistake: Using @JsonIgnore
❌ WRONG APPROACH - Don't do this!

@Entity
public class User {
    @Id
    private Long id;
    private String email;

    @JsonIgnore  // ❌ BAD! This is NOT the solution!
    private String password;

    @JsonIgnore  // ❌ BAD! Still exposes entity structure!
    @OneToMany
    private List<Reservation> reservations;
}

// Then returning entity directly
@GetMapping("/users/{id}")
public User getUser(@PathVariable Long id) {
    return userRepository.findById(id).get();  // ❌ WRONG!
}
Why this is wrong:

❌ Still couples API to database structure
❌ If you change DB, your API changes
❌ Can't have different representations for different endpoints
❌ Performance issues (lazy loading, N+1 queries)
❌ You will lose points for this!
✅ CORRECT APPROACH - Use DTOs

@Entity
public class User {
    @Id
    private Long id;
    private String email;
    private String password;  // No @JsonIgnore needed

    @OneToMany
    private List<Reservation> reservations;
}

public class UserResponse {
    private Long id;
    private String email;
    // Only what the client needs
}

@GetMapping("/users/{id}")
public UserResponse getUser(@PathVariable Long id) {
    User user = userRepository.findById(id).get();
    return mapToResponse(user);  // ✅ CORRECT!
}
🧪 Part 4: Testing & Quality (15 minutes)
4.1 Why Write Tests?
Testing will be evaluated in your final project!

Benefits:

✅ Catch bugs before they reach production
✅ Confidence when refactoring
✅ Living documentation
✅ Professional development practice
You need at least 5 passing unit tests in your final project.

💡 Pro Tip: Test classes don't need to follow the 20-line rule as strictly as production code. However, if your test methods become too long (50+ lines), consider:

Extracting helper methods for test setup (e.g., createValidUser(), createTestBook())
Splitting into multiple test classes by feature (e.g., LoanCreationTest, LoanValidationTest, LoanReturnTest)
Using @BeforeEach to reduce repeated setup code
4.2 Unit Testing with JUnit 5
Test structure: Arrange → Act → Assert

💡 Note on @SpringBootTest: The examples below use @SpringBootTest which loads the entire Spring context. This is good for learning, but for faster tests in production code, consider:

@WebMvcTest for testing controllers only
@DataJpaTest for testing repositories only
Plain JUnit tests with @Mock for testing services
For your project, @SpringBootTest is acceptable and easier to use.

@SpringBootTest
public class LoanServiceTest {

    @Autowired
    private LoanService loanService;

    @MockBean
    private LoanRepository loanRepository;

    @MockBean
    private BookRepository bookRepository;

    @MockBean
    private UserRepository userRepository;

    @Test
    @DisplayName("Should create loan when book is available and user is eligible")
    public void testBorrowBook_Success() {
        // Arrange
        BorrowRequest request = new BorrowRequest();
        request.setUserId(1L);
        request.setBookId(1L);

        User user = new User();
        user.setId(1L);
        user.setName("John Doe");
        user.setActive(true);

        Book book = new Book();
        book.setId(1L);
        book.setTitle("Clean Code");
        book.setTotalCopies(5);
        book.setLoanedCopies(2);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(loanRepository.findOverdueByUserId(1L)).thenReturn(Collections.emptyList());
        when(loanRepository.findActiveByUserId(1L)).thenReturn(Collections.emptyList());

        // Act
        LoanResponse response = loanService.borrowBook(request);

        // Assert
        assertNotNull(response);
        assertEquals("Clean Code", response.getBookTitle());
        assertEquals("John Doe", response.getUserName());
        verify(loanRepository, times(1)).save(any(Loan.class));
    }

    @Test
    @DisplayName("Should throw exception when book not found")
    public void testBorrowBook_BookNotFound() {
        // Arrange
        BorrowRequest request = new BorrowRequest();
        request.setUserId(1L);
        request.setBookId(999L);

        User user = new User();
        user.setId(1L);
        user.setActive(true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(BookNotFoundException.class, () -> {
            loanService.borrowBook(request);
        });
    }

    @Test
    @DisplayName("Should throw exception when book is not available")
    public void testBorrowBook_BookNotAvailable() {
        // Arrange
        BorrowRequest request = new BorrowRequest();
        request.setUserId(1L);
        request.setBookId(1L);

        User user = new User();
        user.setId(1L);
        user.setActive(true);

        Book book = new Book();
        book.setId(1L);
        book.setTotalCopies(3);
        book.setLoanedCopies(3);  // All copies are loaned

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(loanRepository.findOverdueByUserId(1L)).thenReturn(Collections.emptyList());
        when(loanRepository.findActiveByUserId(1L)).thenReturn(Collections.emptyList());

        // Act & Assert
        assertThrows(BookNotAvailableException.class, () -> {
            loanService.borrowBook(request);
        });
    }

    @Test
    @DisplayName("Should throw exception when user has overdue books")
    public void testBorrowBook_UserHasOverdueBooks() {
        // Arrange
        BorrowRequest request = new BorrowRequest();
        request.setUserId(1L);
        request.setBookId(1L);

        User user = new User();
        user.setId(1L);
        user.setActive(true);

        Loan overdueLoan = new Loan();
        overdueLoan.setDueDate(LocalDate.now().minusDays(5));

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(loanRepository.findOverdueByUserId(1L)).thenReturn(List.of(overdueLoan));

        // Act & Assert
        assertThrows(OverdueBooksException.class, () -> {
            loanService.borrowBook(request);
        });
    }

    @Test
    @DisplayName("Should find loan by ID")
    public void testFindById_Success() {
        // Arrange
        Loan loan = new Loan();
        loan.setId(1L);

        Book book = new Book();
        book.setTitle("Clean Code");
        loan.setBook(book);

        User user = new User();
        user.setName("John Doe");
        loan.setUser(user);

        when(loanRepository.findById(1L)).thenReturn(Optional.of(loan));

        // Act
        LoanResponse response = loanService.findByIdAsResponse(1L);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Clean Code", response.getBookTitle());
        assertEquals("John Doe", response.getUserName());
    }
}
Key annotations:

@SpringBootTest: Load Spring context
@MockBean: Mock dependencies
@Test: Mark test method
@DisplayName: Descriptive test name
Assertion methods:

assertEquals(expected, actual)
assertNotNull(value)
assertTrue(condition)
assertThrows(ExceptionClass.class, () -> { ... })
4.3 What to Test (Minimum 5 Tests)
For your final project, test:

✅ Happy path: Normal successful operations

testBorrowBook_Success()
testFindById_Success()
✅ Error cases: Expected exceptions

testBorrowBook_BookNotFound()
testBorrowBook_BookNotAvailable()
testBorrowBook_UserHasOverdueBooks()
✅ Business rules: Validation logic

testBorrowBook_UserInactive()
testBorrowBook_LoanLimitExceeded()
✅ Edge cases: Boundary conditions

testBorrowBook_LastCopyAvailable()
testReturnBook_OnTime()
4.4 Logging Best Practices
Good logging helps debugging in production!

Setup (in your service):

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    public OrderResponse create(CreateOrderRequest request) {
        log.info("Creating order for customer {} with {} items",
                 request.getCustomerId(),
                 request.getItems().size());

        try {
            Customer customer = findCustomer(request.getCustomerId());
            validateStock(request.getItems());

            Order saved = saveOrder(customer, request);

            log.info("Order created successfully with ID: {}", saved.getId());
            return toResponse(saved);

        } catch (InsufficientStockException e) {
            log.warn("Insufficient stock for order request from customer {}",
                     request.getCustomerId());
            throw e;

        } catch (Exception e) {
            log.error("Unexpected error creating order", e);
            throw new OrderException("Failed to create order");
        }
    }
}
Log levels:

log.trace(): Very detailed (rarely used)
log.debug(): Debugging information
log.info(): Important events (use this most)
log.warn(): Warnings (potential issues)
log.error(): Errors (requires attention)
What to log:

✅ Important business operations (creation, deletion)
✅ External calls (database, APIs)
✅ Errors and exceptions
✅ User actions (with user ID, not password!)
What NOT to log:

❌ Passwords or sensitive data
❌ Every single line of code
❌ Redundant information
📋 Summary: Final Project Evaluation Checklist
✅ Clean Code & Architecture
 Clear, descriptive names (classes, methods, variables)
 Methods under 20 lines each
 No duplicated code (DRY principle)
 Proper package structure (controller/service/repository)
 Single Responsibility per class
 Strategic comments (explain WHY, not WHAT)
 No magic numbers (use named constants)
 ALL comments in English (not Chinese) - points will be deducted for Chinese comments
✅ Exception Handling
 Custom exception classes created
 @RestControllerAdvice with @ExceptionHandler
 Standardized ErrorResponse format
 Appropriate HTTP status codes (404, 400, 409, 500)
 Clear error messages
✅ DTO Pattern
 Request DTOs for POST/PUT endpoints
 Response DTOs for GET endpoints
 Never expose @Entity directly
 Manual or MapStruct mapping methods
 Validation annotations on Request DTOs
✅ Tests & Quality
 At least 5 unit tests written
 Tests cover happy path and error cases
 All tests pass
 Logging added to service methods
 Appropriate log levels used
🎯 Key Takeaways
Clean Code is not optional — it's a major part of your grade!
Short methods — if it doesn't fit on your screen, it's too long
No magic numbers — use named constants to make your code self-documenting
Custom exceptions — create specific exceptions for your domain
DTOs always — never expose entities in your API, don't use @JsonIgnore!
Test your code — at least 5 tests, prove your code works
Log important events — you'll thank yourself later
English only for comments — Chinese will cost you points!
Test classes can be longer — split into multiple classes/helper methods if needed
📚 Additional Resources
Books:

Clean Code by Robert C. Martin
Effective Java by Joshua Bloch
Documentation:

Spring Boot Testing
JUnit 5 User Guide
SLF4J Manual
Validation Annotations:

@NotNull, @NotEmpty, @NotBlank
@Size(min=x, max=y)
@Min, @Max
@Email, @Pattern
@Future, @Past
Good luck! 🚀