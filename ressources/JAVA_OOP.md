# Course: Introduction to Object-Oriented Programming in Java

## 1. Why Object-Oriented Programming?

### Let's Build a Video Game: The Problem

Imagine you're creating a simple RPG video game with characters. In **procedural programming** (what you know), here's what your code would look like:

```java
// Character 1
String character1Name = "Warrior";
int character1Health = 100;
int character1AttackPower = 20;
int character1X = 0;
int character1Y = 0;

// Character 2
String character2Name = "Mage";
int character2Health = 80;
int character2AttackPower = 35;
int character2X = 10;
int character2Y = 5;

// Character 3
String character3Name = "Archer";
int character3Health = 90;
int character3AttackPower = 25;
int character3X = 5;
int character3Y = 10;

// Making character 1 attack character 2
character2Health = character2Health - character1AttackPower;

// Moving character 1
character1X = character1X + 1;
character1Y = character1Y + 1;

// Is character 1 alive?
if (character1Health > 0) {
    System.out.println(character1Name + " is alive!");
}
```

### This Becomes a NIGHTMARE! 🔥

**Problems:**

1. **What if you have 100 characters?** You'd need 500+ variables!
2. **Adding a new property?** (like `mana` or `level`) - You must create 100 new variables
3. **Where's the logic?** The attack code is scattered everywhere
4. **Copy-paste hell:** The "is alive" check is repeated for every character
5. **Error-prone:** Easy to mix up `character1Health` with `character2Health`
6. **Functions are disconnected:**

```java
void attackCharacter(int attackerPower, int targetHealth) {
    // Wait, which character is attacking which?
    // How do I update the right health variable?
}
```

### The Solution: Think Like the Real World 🌍

In real life, a **warrior** is a "thing" that:

- **HAS properties:** health, attack power, position
- **CAN DO things:** attack, move, defend

This is exactly what OOP does!

**Note**: The example below uses public attributes for simplicity. As you'll learn in Section 3, best practice is to use `private` attributes with getters/setters for better encapsulation.

```java
// Create a Character "blueprint"
public class Character {
    // Properties (what it HAS)
    String name;
    int health;
    int attackPower;
    int x, y;

    // Behaviors (what it CAN DO)
    void attack(Character target) {
        target.health = target.health - this.attackPower;
        System.out.println(name + " attacks " + target.name);
    }

    void move(int newX, int newY) {
        x = newX;
        y = newY;
    }

    boolean isAlive() {
        return health > 0;
    }
}

// Now creating characters is simple!
Character warrior = new Character();
warrior.name = "Warrior";
warrior.health = 100;
warrior.attackPower = 20;

Character mage = new Character();
mage.name = "Mage";
mage.health = 80;
mage.attackPower = 35;

// Clear, readable code
warrior.attack(mage);
warrior.move(1, 1);

if (warrior.isAlive()) {
    System.out.println(warrior.name + " is alive!");
}
```

### Why is this BETTER? ✨

| Procedural                                                        | Object-Oriented                      |
| ----------------------------------------------------------------- | ------------------------------------ |
| `character1Health = character1Health - character2AttackPower;` 😵 | `warrior.attack(mage);` ✅           |
| 500 variables for 100 characters                                  | 100 objects, clean and organized     |
| Attack logic everywhere                                           | Attack logic in ONE place            |
| Easy to make mistakes                                             | Hard to mess up                      |
| Adding a property = nightmare                                     | Adding a property = modify one class |

### Real-World Analogy 🚗

**Procedural thinking:**

- "A car has: 4 values for wheel positions, 1 value for speed, 1 value for fuel..."
- Functions: `accelerate(carSpeed)`, `brake(carSpeed)`, `refuel(carFuel)`

**OOP thinking:**

- "A car is a THING that HAS wheels, speed, fuel..."
- "A car CAN accelerate(), brake(), refuel()"

```java
// Which is clearer?
accelerate(car1Speed);              // Procedural 😕
car.accelerate();                   // OOP ✅
```

### The Key Insight 💡

**OOP allows you to model the real world naturally:**

- **Objects** = Things (warrior, car, bank account)
- **Attributes** = What they have (health, speed, balance)
- **Methods** = What they do (attack, accelerate, withdraw)

Everything is **grouped together logically**, just like in real life!

---

---

## 2. Fundamental Concepts

### 2.1 Class vs Object

**Simple analogy**:

- A **class** = the architect's blueprint for a house
- An **object** = a house built from that blueprint

**Note**: The examples in sections 2.1-2.3 use package-private (default) access modifiers for simplicity to focus on basic concepts. Starting from section 3, we'll learn about proper encapsulation with `private` attributes.

```java
// CLASS = the mold, the template
public class Student {
    // Attributes (data)
    String name;
    int age;
    double average;

    // Method (behavior)
    void introduce() {
        System.out.println("My name is " + name);
    }
}
```

```java
// OBJECTS = instances created from the class
Student student1 = new Student();
student1.name = "Alice";
student1.age = 20;

Student student2 = new Student();
student2.name = "Bob";
student2.age = 22;

// Two different objects created from the same class
```

**Key point**: You can create as many objects as you want from a single class.

---

### 2.2 Attributes (instance variables)

Attributes define the **state** of an object. Each object has its own attribute values.

```java
public class Car {
    String brand;      // Attribute
    String color;      // Attribute
    int speed;         // Attribute
}
```

**Important**: Each `Car` object will have its own brand, color, and speed.

---

### 2.3 Methods

Methods define the **behavior** of an object: what it can do.

```java
public class Car {
    String brand;
    int speed;

    // Method to accelerate
    void accelerate() {
        speed = speed + 10;
    }

    // Method to display state
    void displaySpeed() {
        System.out.println("Current speed: " + speed + " km/h");
    }
}
```

---

### 2.4 Constructor: creating objects properly

**Problem**: Currently, to initialize an object, you have to do:

```java
Student s = new Student();
s.name = "Alice";
s.age = 20;
s.average = 15.5;
```

**Solution**: The constructor allows you to initialize an object in a single line.

```java
public class Student {
    String name;
    int age;
    double average;

    // CONSTRUCTOR: same name as the class, no return type
    public Student(String n, int a, double m) {
        name = n;
        age = a;
        average = m;
    }
}

// Usage
Student s = new Student("Alice", 20, 15.5);
```

**Key points**:

- If you don't create a constructor, Java provides a default one (without parameters)
- You can have multiple constructors (overloading)

---

## 3. Java Specificities

### 3.1 Encapsulation and Access Modifiers

**Principle**: Protect object data and control access.

```java
public class BankAccount {
    // PRIVATE: accessible only within this class
    private double balance;

    // PUBLIC: accessible everywhere
    public void deposit(double amount) {
        if (amount > 0) {
            balance = balance + amount;
        }
    }

    public double getBalance() {
        return balance;
    }
}
```

**Main modifiers**:

- `private`: accessible only within the class
- `public`: accessible everywhere
- (There's also `protected` and default modifier, but we'll see those later)

**Best practice rule**:

- Attributes → `private`
- Methods that should be used from outside → `public`
- Internal methods → `private`

---

### 3.2 Getters and Setters

Since attributes are `private`, how do we access them from outside?

```java
public class Person {
    private String name;
    private int age;

    // GETTER: to read the name value
    public String getName() {
        return name;
    }

    // SETTER: to modify the name value
    public void setName(String n) {
        if (n != null && !n.trim().isEmpty()) {
            name = n;
        }
    }

    // GETTER: to read the age value
    public int getAge() {
        return age;
    }

    // SETTER: to modify the age value (with validation)
    public void setAge(int a) {
        if (a > 0 && a < 150) {
            age = a;
        }
    }
}
```

**Usage**:

```java
Person p = new Person();
p.setName("Alice");
p.setAge(25);

System.out.println(p.getName());  // Display: Alice
System.out.println(p.getAge());   // Display: 25
```

**Why is this useful?**

- You can add validation (check that age > 0)
- You can change the internal implementation without changing external usage
- You maintain control over your data

---

### 3.3 The `this` keyword

`this` refers to the current object.

```java
public class Person {
    private String name;

    // Without 'this' - parameter names must differ
    public void setName(String n) {
        name = n;  // Which 'name'? Ambiguous!
    }

    // With 'this' - clearer and allows same parameter name
    public void setName(String name) {
        this.name = name;  // 'this.name' = attribute, 'name' = parameter
    }
}
```

**Main uses of `this`**:

1. Distinguish attributes from parameters
2. Call another constructor from a constructor
3. Pass the current object as a parameter

---

### 3.4 Static vs Instance

**Instance variables/methods**: belong to each object

**Static variables/methods**: belong to the class itself

```java
public class Counter {
    // INSTANCE variable: each object has its own
    private int count;

    // STATIC variable: shared by all objects
    private static int totalCount = 0;

    public Counter() {
        count = 0;
        totalCount++;  // Increments for every new object created
    }

    // Instance method: needs an object
    public void increment() {
        count++;
    }

    // Static method: can be called without an object
    public static int getTotalCount() {
        return totalCount;
    }
}
```

**Usage**:

```java
Counter c1 = new Counter();
Counter c2 = new Counter();
Counter c3 = new Counter();

// Static method: called on the class
System.out.println(Counter.getTotalCount());  // Display: 3
```

---

## 4. The Four Pillars of OOP

### 4.1 Encapsulation

**Definition**: Hide implementation details and expose only what's necessary.

```java
// ✅ GOOD: Implementation is hidden
public class BankAccount {
    private double balance;
    private List<Transaction> transactions;

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            transactions.add(new Transaction("deposit", amount));
        }
    }

    public double getBalance() {
        return balance;
    }
}

// ❌ BAD: Everything exposed
public class BankAccount {
    public double balance;
    public List<Transaction> transactions;
}
```

**Advantage**: You can change the internal implementation without breaking code that uses the class.

---

### 4.2 Inheritance

**Definition**: A class can inherit properties and methods from another class.

```java
// PARENT class (or superclass)
public class Animal {
    protected String name;
    protected int age;

    public Animal(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public void eat() {
        System.out.println(name + " is eating");
    }

    public void sleep() {
        System.out.println(name + " is sleeping");
    }
}

// CHILD class (or subclass)
public class Dog extends Animal {
    private String breed;

    public Dog(String name, int age, String breed) {
        super(name, age);
        this.breed = breed;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public void bark() {
        System.out.println(name + " is barking: Woof!");
    }
}

public class Cat extends Animal {
    public Cat(String name, int age) {
        super(name, age);
    }

    public void meow() {
        System.out.println(name + " is meowing: Meow!");
    }
}
```

**Usage**:

```java
Dog myDog = new Dog("Rex", 3, "Golden Retriever");
myDog.eat();    // Inherited from Animal
myDog.bark();   // Specific to Dog
System.out.println(myDog.getName() + " is " + myDog.getAge() + " years old");

Cat myCat = new Cat("Whiskers", 2);
myCat.eat();    // Inherited from Animal
myCat.meow();   // Specific to Cat
```

**Key points**:

- `extends` keyword to inherit
- The child class inherits all non-private members
- Java only supports single inheritance (one parent class)

---

### 4.3 Polymorphism

**Definition**: An object can take multiple forms.

**Example 1: Method Overriding**

Note: This is a simplified example to demonstrate polymorphism. For a more complete implementation with constructors and attributes, see section 4.2.

```java
public class Animal {
    protected String name;

    public Animal(String name) {
        this.name = name;
    }

    public void makeSound() {
        System.out.println(name + " makes some generic sound");
    }
}

public class Dog extends Animal {
    public Dog(String name) {
        super(name);
    }

    @Override
    public void makeSound() {
        System.out.println(name + " says: Woof!");
    }
}

public class Cat extends Animal {
    public Cat(String name) {
        super(name);
    }

    @Override
    public void makeSound() {
        System.out.println(name + " says: Meow!");
    }
}
```

**Usage**:

```java
Animal myAnimal = new Dog("Rex");
myAnimal.makeSound();  // Display: Rex says: Woof!

myAnimal = new Cat("Whiskers");
myAnimal.makeSound();  // Display: Whiskers says: Meow!

// The power of polymorphism: same variable type (Animal), different behaviors!
```

**Example 2: Method Overloading**

```java
public class Calculator {
    // Same method name, different parameters
    public int add(int a, int b) {
        return a + b;
    }

    public double add(double a, double b) {
        return a + b;
    }

    public int add(int a, int b, int c) {
        return a + b + c;
    }
}
```

---

### 4.4 Abstraction

**Definition**: Show only essential features, hide complex details.

**With abstract classes**:

```java
public abstract class Shape {
    protected String color;

    public Shape(String color) {
        this.color = color;
    }

    // Abstract method: no implementation
    public abstract double calculateArea();

    // Concrete method: has implementation
    public void displayColor() {
        System.out.println("Color: " + color);
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }
}

public class Circle extends Shape {
    private double radius;

    public Circle(String color, double radius) {
        super(color);
        this.radius = radius;
    }

    public double getRadius() {
        return radius;
    }

    public void setRadius(double radius) {
        this.radius = radius;
    }

    @Override
    public double calculateArea() {
        return Math.PI * radius * radius;
    }
}

public class Rectangle extends Shape {
    private double width;
    private double height;

    public Rectangle(String color, double width, double height) {
        super(color);
        this.width = width;
        this.height = height;
    }

    public double getWidth() {
        return width;
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    @Override
    public double calculateArea() {
        return width * height;
    }
}
```

**Usage**:

```java
Shape circle = new Circle("Red", 5.0);
circle.displayColor();
System.out.println("Area: " + circle.calculateArea());

Shape rectangle = new Rectangle("Blue", 4.0, 6.0);
rectangle.displayColor();
System.out.println("Area: " + rectangle.calculateArea());
```

**Key points**:

- You cannot instantiate an abstract class
- Child classes must implement all abstract methods
- Abstract classes can have both abstract and concrete methods

---

## 5. Interfaces

**Definition**: A contract that classes must follow. Contains only method signatures (until Java 8).

```java
public interface Drawable {
    void draw();  // No implementation
    void resize(int width, int height);
}

public interface Movable {
    void move(int x, int y);
}

// A class can implement multiple interfaces
public class GraphicRectangle implements Drawable, Movable {
    private int x, y;
    private int width, height;

    public GraphicRectangle(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    @Override
    public void draw() {
        System.out.println("Drawing rectangle at (" + x + ", " + y + ")");
    }

    @Override
    public void resize(int width, int height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public void move(int x, int y) {
        this.x = x;
        this.y = y;
    }
}
```

### Abstract Class vs Interface

| Abstract Class                      | Interface                              |
| ----------------------------------- | -------------------------------------- |
| Can have attributes                 | Only constants (until Java 8)          |
| Can have concrete methods           | Only abstract methods (until Java 8)   |
| Single inheritance (`extends`)      | Multiple implementation (`implements`) |
| Can have constructors               | Cannot have constructors               |
| Use when: classes share common code | Use when: defining a contract/behavior |

---

## 6. Best Practices and Clean Code

### 6.1 Naming Conventions

```java
// ✅ GOOD: Clear and descriptive names
public class UserAccount {
    private String emailAddress;
    private double accountBalance;

    public void withdrawMoney(double amount) {
        // ...
    }

    public boolean isAccountActive() {
        return accountBalance > 0;
    }
}

// ❌ BAD: Unclear abbreviations
public class UsrAcc {
    private String em;
    private double bal;

    public void wd(double amt) {
        // ...
    }

    public boolean isAct() {
        return bal > 0;
    }
}
```

**Conventions**:

- Classes: `PascalCase` (first letter uppercase)
- Methods and variables: `camelCase` (first letter lowercase)
- Constants: `UPPER_SNAKE_CASE`
- Boolean methods: start with `is`, `has`, `can`

---

### 6.2 Single Responsibility Principle

Each class should have ONE reason to change.

```java
// ✅ GOOD: Each class has one responsibility
public class User {
    private String name;
    private String email;

    // Getters and setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}

public class EmailService {
    public void sendEmail(User user, String message) {
        // Email sending logic
        System.out.println("Sending email to " + user.getEmail());
    }
}

public class UserRepository {
    public void saveUser(User user) {
        // Database logic
        System.out.println("Saving user: " + user.getName());
    }
}

// ❌ BAD: God class doing everything
public class User {
    private String name;
    private String email;

    public void sendEmail(String message) {
        // Email logic
    }

    public void saveToDatabase() {
        // Database logic
    }

    public void validateEmail() {
        // Validation logic
    }

    // Too many responsibilities!
}
```

---

### 6.3 Don't Repeat Yourself (DRY)

```java
// ❌ BAD: Repetitive code
public class Student {
    public boolean hasPassed() {
        double sum = 0;
        for (double grade : grades) {
            sum += grade;
        }
        return (sum / grades.size()) >= 10.0;
    }

    public String getPerformanceLevel() {
        double sum = 0;
        for (double grade : grades) {
            sum += grade;
        }
        double avg = sum / grades.size();

        if (avg >= 16) return "Excellent";
        if (avg >= 14) return "Very Good";
        if (avg >= 12) return "Good";
        if (avg >= 10) return "Pass";
        return "Fail";
    }
}

// ✅ GOOD: Extract common logic
public class Student {
    private List<Double> grades;

    private double calculateAverage() {
        double sum = 0;
        for (double grade : grades) {
            sum += grade;
        }
        return sum / grades.size();
    }

    public boolean hasPassed() {
        return calculateAverage() >= 10.0;
    }

    public String getPerformanceLevel() {
        double avg = calculateAverage();

        if (avg >= 16) return "Excellent";
        if (avg >= 14) return "Very Good";
        if (avg >= 12) return "Good";
        if (avg >= 10) return "Pass";
        return "Fail";
    }

    public double getAverage() {
        return calculateAverage();
    }
}
```

---

### 6.4 Use Meaningful Constants

```java
// ❌ BAD: Magic numbers
public class BankAccount {
    public void withdraw(double amount) {
        if (amount > 5000) {
            System.out.println("Exceeds maximum withdrawal");
        }
        if (balance - amount < 100) {
            System.out.println("Minimum balance required");
        }
    }
}

// ✅ GOOD: Named constants
public class BankAccount {
    private static final double MAXIMUM_WITHDRAWAL = 5000.0;
    private static final double MINIMUM_BALANCE = 100.0;

    public void withdraw(double amount) {
        if (amount > MAXIMUM_WITHDRAWAL) {
            System.out.println("Exceeds maximum withdrawal");
        }
        if (balance - amount < MINIMUM_BALANCE) {
            System.out.println("Minimum balance required");
        }
    }
}
```

---

### 6.5 Comments: When and How

**Rule**: Code should be self-explanatory. Comments explain WHY, not WHAT.

```java
// ✅ GOOD: Comment explains business logic
public class PricingEngine {
    /**
     * Applies early bird discount for bookings made 30+ days in advance.
     * Business rule: Encourage advance bookings to improve cash flow.
     */
    public double applyEarlyBirdDiscount(double price, int daysInAdvance) {
        if (daysInAdvance >= 30) {
            return price * 0.85;  // 15% discount
        }
        return price;
    }
}

// ❌ BAD: Useless comments
public class Calculator {
    // This method adds two numbers
    public int add(int a, int b) {
        // Return the sum of a and b
        return a + b;  // Adding a and b
    }
}

// ✅ GOOD: No comment needed, code is clear
public class Calculator {
    public int add(int a, int b) {
        return a + b;
    }
}
```

---

### 6.6 Proper Indentation and Formatting

```java
// ✅ GOOD: Consistent formatting
public class Product {
    private String name;
    private double price;

    public Product(String name, double price) {
        this.name = name;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double calculateDiscountedPrice(double discountPercentage) {
        if (discountPercentage < 0 || discountPercentage > 100) {
            throw new IllegalArgumentException("Invalid discount");
        }

        return price * (1 - discountPercentage / 100);
    }
}

// ❌ BAD: Inconsistent, messy
public class Product{
private String name;
private double price;
public Product(String name,double price){
this.name=name;
this.price=price;}
public double calculateDiscountedPrice(double discountPercentage){
if(discountPercentage<0||discountPercentage>100){throw new IllegalArgumentException("Invalid discount");}
return price*(1-discountPercentage/100);}}
```

**Use IDE auto-formatting** (IntelliJ: Ctrl+Alt+L, Eclipse: Ctrl+Shift+F)

---

### 6.7 Validation and Error Handling

Always validate input, especially in setters and public methods.

```java
// ✅ GOOD: Input validation
public class Person {
    private String name;
    private int age;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.name = name.trim();
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age < 0 || age > 150) {
            throw new IllegalArgumentException(
                "Age must be between 0 and 150, got: " + age
            );
        }
        this.age = age;
    }
}

// ❌ BAD: No validation
public class Person {
    private String name;
    private int age;

    public void setAge(int age) {
        this.age = age;  // What if age is -5 or 999?
    }

    public void setName(String name) {
        this.name = name;  // What if name is null?
    }
}
```

---

### 6.8 Keep Classes Focused

Each class should have a single responsibility.

```java
// ✅ GOOD: Separated responsibilities
public class User {
    private String email;
    private String passwordHash;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}

public class UserValidator {
    public boolean isValidEmail(String email) {
        return email.contains("@") && email.contains(".");
    }
}

public class UserRepository {
    public void save(User user) {
        // Database logic
    }
}

// ❌ BAD: God class doing everything
public class User {
    private String email;
    private String password;

    public boolean isValidEmail() {
        return email.contains("@");
    }

    public void saveToDatabase() {
        // Database connection logic
        // SQL queries
    }

    public void sendWelcomeEmail() {
        // Email sending logic
    }
}
```

---

### 6.9 Use Java Collections Properly

```java
// ✅ GOOD: Use appropriate collection types
public class Classroom {
    private List<Student> students;              // Order matters, preserves insertion order
    private Set<String> uniqueStudentIds;        // No duplicates allowed
    private Map<String, Double> averageByStudentId;  // Key-value pairs: studentId -> average

    public Classroom() {
        this.students = new ArrayList<>();
        this.uniqueStudentIds = new HashSet<>();
        this.averageByStudentId = new HashMap<>();
    }
}

// ❌ BAD: Arrays for dynamic collections
public class Classroom {
    private Student[] students = new Student[100];  // Fixed size, wasteful
    private int studentCount = 0;
}
```

---

### 6.10 Professional Code Example

Here's a complete example following all clean code principles:

```java
/**
 * Represents a bank account with basic operations.
 * Ensures data integrity through validation and encapsulation.
 */
public class BankAccount {
    private static final double MINIMUM_BALANCE = 0.0;
    private static final double MAXIMUM_WITHDRAWAL = 5000.0;

    private String accountNumber;
    private String ownerName;
    private double balance;

    public BankAccount(String accountNumber, String ownerName, double initialBalance) {
        validateAccountNumber(accountNumber);
        validateOwnerName(ownerName);
        validateInitialBalance(initialBalance);

        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.balance = initialBalance;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        balance += amount;
    }

    public void withdraw(double amount) {
        validateWithdrawalAmount(amount);

        if (!hasSufficientBalance(amount)) {
            throw new IllegalStateException(
                "Insufficient balance. Available: " + balance
            );
        }

        balance -= amount;
    }

    public double getBalance() {
        return balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    private boolean hasSufficientBalance(double amount) {
        return balance - amount >= MINIMUM_BALANCE;
    }

    private void validateWithdrawalAmount(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        if (amount > MAXIMUM_WITHDRAWAL) {
            throw new IllegalArgumentException(
                "Withdrawal exceeds maximum limit of " + MAXIMUM_WITHDRAWAL
            );
        }
    }

    private void validateAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number cannot be empty");
        }
    }

    private void validateOwnerName(String ownerName) {
        if (ownerName == null || ownerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Owner name cannot be empty");
        }
    }

    private void validateInitialBalance(double initialBalance) {
        if (initialBalance < MINIMUM_BALANCE) {
            throw new IllegalArgumentException(
                "Initial balance must be at least " + MINIMUM_BALANCE
            );
        }
    }
}
```

**What makes this code clean:**

- Clear naming conventions
- Single responsibility per method
- Input validation
- No magic numbers
- Proper encapsulation
- Meaningful comments only where needed
- Complete getter methods for all private attributes

---

## 7. For Next Week

You will need to create your own classes following the principles seen today:

- Encapsulation
- Appropriate constructors
- Getters/Setters when necessary
- Methods that make sense for your objects
- **Clean code practices**

The exercises will give you guidance, but you'll need to research and experiment on your own. **You learn by coding!**

---

## Summary Checklist ✅

When creating a Java class, make sure to:

1. **Use meaningful names** for classes, methods, and variables
2. **Make attributes private** and provide getters/setters
3. **Create constructors** for easy object initialization
4. **Validate inputs** in setters and public methods
5. **Follow Single Responsibility Principle** - one class, one job
6. **Use constants** instead of magic numbers
7. **Write self-documenting code** - minimize comments
8. **Format consistently** - use IDE auto-formatting
9. **Think about inheritance** when modeling related objects
10. **Test your code** - create objects and verify behavior

Good luck with your OOP journey! 🚀
