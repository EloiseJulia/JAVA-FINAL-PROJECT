# Course: Inheritance & Polymorphism in Java 🎓

**Level:** Intermediate OOP  
**Prerequisites:** Classes, Objects, Encapsulation, Methods

---

## 🎯 Learning Objectives

By the end of this lesson, you will understand:

- Why inheritance exists and when to use it
- How to create class hierarchies with `extends`
- What polymorphism is and why it's powerful
- The difference between abstract classes and interfaces
- When to use `super` keyword
- Method overriding vs overloading

---

## 1. The Problem: Code Duplication 🤔

### Without Inheritance

Imagine you're building a zoo management system:

```java
public class Dog {
    private String name;
    private int age;

    public void eat() {
        System.out.println(name + " is eating");
    }

    public void sleep() {
        System.out.println(name + " is sleeping");
    }

    public void bark() {
        System.out.println("Woof!");
    }
}

public class Cat {
    private String name;
    private int age;

    public void eat() {
        System.out.println(name + " is eating");
    }

    public void sleep() {
        System.out.println(name + " is sleeping");
    }

    public void meow() {
        System.out.println("Meow!");
    }
}

public class Bird {
    private String name;
    private int age;

    public void eat() {
        System.out.println(name + " is eating");
    }

    public void sleep() {
        System.out.println(name + " is sleeping");
    }

    public void fly() {
        System.out.println("Flying!");
    }
}
```

**Problem:**

- `name` and `age` repeated 3 times ❌
- `eat()` and `sleep()` repeated 3 times ❌
- If we need to change `eat()`, we must change it in 3 places ❌

**This violates DRY principle: Don't Repeat Yourself!**

---

## 2. The Solution: Inheritance 🌳

### With Inheritance

```java
// Parent class (also called: superclass, base class)
public class Animal {
    private String name;
    private int age;

    public Animal(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public void eat() {
        System.out.println(name + " is eating");
    }

    public void sleep() {
        System.out.println(name + " is sleeping");
    }

    public String getName() {
        return name;
    }
}

// Child classes (also called: subclass, derived class)
public class Dog extends Animal {
    public Dog(String name, int age) {
        super(name, age);  // Call parent constructor
    }

    public void bark() {
        System.out.println("Woof!");
    }
}

public class Cat extends Animal {
    public Cat(String name, int age) {
        super(name, age);
    }

    public void meow() {
        System.out.println("Meow!");
    }
}

public class Bird extends Animal {
    public Bird(String name, int age) {
        super(name, age);
    }

    public void fly() {
        System.out.println("Flying!");
    }
}
```

**Benefits:**

- ✅ Common code in ONE place (Animal)
- ✅ Easy to maintain
- ✅ Each child has its specific behavior
- ✅ Changes to Animal automatically apply to all children

---

## 3. Inheritance Syntax

### Basic Structure

```java
public class Parent {
    // Parent attributes and methods
}

public class Child extends Parent {
    // Child inherits everything from Parent
    // Child can add its own attributes and methods
}
```

### Key Points

**The child class:**

- Gets ALL public and protected attributes from parent
- Gets ALL public and protected methods from parent
- Can ADD its own attributes and methods
- Can OVERRIDE parent methods (change behavior)

**Example:**

```java
Dog myDog = new Dog("Max", 3);
myDog.eat();    // Inherited from Animal
myDog.sleep();  // Inherited from Animal
myDog.bark();   // Dog's own method
```

---

## 4. The `super` Keyword

### What is `super`?

`super` refers to the **parent class**.

### Use Case 1: Call Parent Constructor

```java
public class Animal {
    private String name;

    public Animal(String name) {
        this.name = name;
    }
}

public class Dog extends Animal {
    private String breed;

    public Dog(String name, String breed) {
        super(name);        // Call parent constructor FIRST
        this.breed = breed; // Then initialize child attributes
    }
}
```

**Important:** `super()` must be the FIRST line in child constructor!

### Use Case 2: Call Parent Method

```java
public class Animal {
    public void makeSound() {
        System.out.println("Some generic sound");
    }
}

public class Dog extends Animal {
    @Override
    public void makeSound() {
        super.makeSound();  // Call parent version first
        System.out.println("Woof!");  // Add child behavior
    }
}
```

---

## 5. Method Overriding

### What is Overriding?

**Overriding** = Changing the behavior of a parent method in the child class.

### Example

```java
public class Animal {
    public void makeSound() {
        System.out.println("Some generic sound");
    }
}

public class Dog extends Animal {
    @Override  // Good practice: use @Override annotation
    public void makeSound() {
        System.out.println("Woof!");
    }
}

public class Cat extends Animal {
    @Override
    public void makeSound() {
        System.out.println("Meow!");
    }
}
```

**Usage:**

```java
Dog dog = new Dog("Max", 3);
dog.makeSound();  // Output: Woof!

Cat cat = new Cat("Luna", 2);
cat.makeSound();  // Output: Meow!
```

**Rules for Overriding:**

- Same method name
- Same parameters
- Same or more accessible (public → public, protected → public)
- Use `@Override` annotation (not required but highly recommended)

---

## 6. Polymorphism: The Power of Inheritance 🎭

### What is Polymorphism?

**Polymorphism** = "Many forms"

- Same method call → Different behavior depending on the object type

### Example

```java
public class Zoo {
    public static void main(String[] args) {
        // All stored as Animal type, but different actual objects
        Animal animal1 = new Dog("Max", 3);
        Animal animal2 = new Cat("Luna", 2);
        Animal animal3 = new Bird("Tweety", 1);

        // Same method call, different behaviors!
        animal1.makeSound();  // Woof!
        animal2.makeSound();  // Meow!
        animal3.makeSound();  // Tweet!
    }
}
```

**This is polymorphism in action!**

### Why is this Powerful?

```java
public class Zoo {
    public void feedAllAnimals(Animal[] animals) {
        for (Animal animal : animals) {
            animal.eat();  // Works for Dog, Cat, Bird, any Animal!
        }
    }
}
```

**Benefits:**

- ✅ Write code once, works for all subclasses
- ✅ Easy to add new animal types
- ✅ Flexible and maintainable code

---

## 7. Abstract Classes

### The Problem

```java
Animal genericAnimal = new Animal("Something", 5);
genericAnimal.makeSound();  // What sound does a generic animal make?
```

**Problem:** You should never create a generic "Animal" - only specific types like Dog, Cat, etc.

### Solution: Abstract Classes

```java
public abstract class Animal {  // abstract keyword
    private String name;
    private int age;

    public Animal(String name, int age) {
        this.name = name;
        this.age = age;
    }

    // Concrete method (has implementation)
    public void eat() {
        System.out.println(name + " is eating");
    }

    // Abstract method (no implementation)
    public abstract void makeSound();  // Child MUST implement this
}

public class Dog extends Animal {
    public Dog(String name, int age) {
        super(name, age);
    }

    @Override
    public void makeSound() {  // MUST implement
        System.out.println("Woof!");
    }
}
```

**Key Points:**

- Cannot create objects of abstract class: `new Animal(...)` ❌
- Can have both abstract and concrete methods
- **Can have constructors** (called by child classes using `super()`)
- Child classes MUST implement all abstract methods
- Use when you have common code but some methods should vary

---

## 8. Interfaces

### What is an Interface?

An **interface** is a contract that classes must follow.

- Contains method signatures (abstract by default)
- Since Java 8+, can also have `default` and `static` methods with implementation
- A class can implement MULTIPLE interfaces

### Syntax

```java
public interface Flyable {
    // Abstract methods (no body)
    void fly();
    void land();

    // Default method (since Java 8) - has implementation
    default void glide() {
        System.out.println("Gliding through the air");
    }

    // Static method (since Java 8)
    static void checkWeather() {
        System.out.println("Checking if it's safe to fly");
    }
}

public interface Swimmable {
    void swim();

    default void float_() {
        System.out.println("Floating on water");
    }
}
```

### Implementing Interfaces

```java
public class Bird extends Animal implements Flyable {
    public Bird(String name, int age) {
        super(name, age);
    }

    @Override
    public void makeSound() {
        System.out.println("Tweet!");
    }

    // Must implement abstract methods
    @Override
    public void fly() {
        System.out.println("Flying high!");
    }

    @Override
    public void land() {
        System.out.println("Landing safely!");
    }

    // Can use default method glide() without overriding
    // OR override it if needed
    @Override
    public void glide() {
        System.out.println("Bird gliding gracefully!");
    }
}

public class Duck extends Animal implements Flyable, Swimmable {
    public Duck(String name, int age) {
        super(name, age);
    }

    @Override
    public void makeSound() {
        System.out.println("Quack!");
    }

    @Override
    public void fly() {
        System.out.println("Duck flying!");
    }

    @Override
    public void land() {
        System.out.println("Duck landing!");
    }

    @Override
    public void swim() {
        System.out.println("Duck swimming!");
    }

    // Inherited default methods: glide() and float_()
    // Can use them without implementing
}
```

**Usage with default methods:**

```java
Duck duck = new Duck("Donald", 2);
duck.glide();    // Uses default implementation from Flyable
duck.float_();   // Uses default implementation from Swimmable

// Static method - called on interface, not object
Flyable.checkWeather();  // "Checking if it's safe to fly"
```

**Key Difference:**

- **extends** = ONE parent class only
- **implements** = MULTIPLE interfaces

---

## 9. Abstract Class vs Interface

### When to Use What?

| Feature          | Abstract Class                         | Interface                                      |
| ---------------- | -------------------------------------- | ---------------------------------------------- |
| **Methods**      | Can have abstract AND concrete methods | Can have abstract, default, and static methods |
| **Variables**    | Can have instance variables            | Only constants (public static final)           |
| **Constructors** | Can have constructors                  | Cannot have constructors                       |
| **Multiple**     | Can extend ONE class only              | Can implement MULTIPLE interfaces              |
| **Access**       | Can have any access modifier           | Methods are public by default                  |
| **When to use**  | IS-A relationship, shared code         | CAN-DO capability, multiple abilities          |

### When to Use What? (Decision Guide)

| Use Abstract Class When                 | Use Interface When              |
| --------------------------------------- | ------------------------------- |
| Classes share common code and state     | No common implementation needed |
| Parent-child "IS-A" relationship        | Multiple unrelated abilities    |
| Want to provide default implementation  | Want to define a contract       |
| Need constructors or instance variables | Need multiple inheritance       |
| Example: Animal → Dog                   | Example: Flyable, Swimmable     |

### Modern Java (8+) Features

**Interfaces can now have:**

- `default` methods - provide default implementation
- `static` methods - utility methods

**This blurs the line, but the main difference remains:**

- Abstract class = shared state (instance variables)
- Interface = shared behavior (methods)

### Example Comparison

**Abstract Class (IS-A relationship):**

```java
abstract class Vehicle {
    protected int speed;  // Instance variable - shared state

    public Vehicle(int speed) {  // Constructor
        this.speed = speed;
    }

    public void accelerate() {  // Concrete method
        speed += 10;
    }

    public abstract void honk();  // Abstract - varies per vehicle
}

class Car extends Vehicle {
    public Car(int speed) {
        super(speed);
    }

    public void honk() {
        System.out.println("Beep beep!");
    }
}
```

**Interface (CAN-DO capability):**

```java
interface Drivable {
    void drive();  // Abstract

    default void startEngine() {  // Default implementation
        System.out.println("Engine starting...");
    }
}

interface Paintable {
    void paint(String color);

    static boolean isValidColor(String color) {  // Static utility
        return color != null && !color.isEmpty();
    }
}

class Car implements Drivable, Paintable {
    public void drive() {
        System.out.println("Driving...");
    }

    public void paint(String color) {
        if (Paintable.isValidColor(color)) {
            System.out.println("Painting " + color);
        }
    }

    // Can use default startEngine() without overriding
}
```

---

## 10. The `final` Keyword

### What is `final`?

The `final` keyword prevents modification or extension.

### Three Uses of `final`

#### 1. Final Variables (Constants)

```java
public class Circle {
    private final double PI = 3.14159;  // Cannot be changed
    private final double radius;

    public Circle(double radius) {
        this.radius = radius;  // Can assign once in constructor
        // this.radius = 10;   // ❌ Error: already assigned
    }
}
```

#### 2. Final Methods (Cannot be Overridden)

```java
public class Animal {
    // This method cannot be overridden by children
    public final void breathe() {
        System.out.println("Breathing...");
    }
}

public class Dog extends Animal {
    @Override
    public void breathe() {  // ❌ Error: Cannot override final method
        System.out.println("Dog breathing");
    }
}
```

**When to use final methods:**

- Core functionality that should never change
- Security-critical methods
- Methods used in constructor (prevents issues)

#### 3. Final Classes (Cannot be Extended)

```java
public final class String {
    // String class is final - cannot be extended
}

public class MyString extends String {  // ❌ Error: Cannot extend final class
}
```

**Examples of final classes in Java:**

- `String`
- `Integer`, `Double`, `Boolean` (wrapper classes)
- `Math`

**When to use final classes:**

- Utility classes (like Math)
- Immutable classes (like String)
- Security-sensitive classes

### Summary Table

| final on | Effect              | Use Case                  |
| -------- | ------------------- | ------------------------- |
| Variable | Cannot change value | Constants                 |
| Method   | Cannot override     | Core functionality        |
| Class    | Cannot extend       | Immutable/Utility classes |

---

## 11. Method Overloading vs Overriding

### Method Overloading

**Same method name, DIFFERENT parameters** (in the same class)

```java
public class Calculator {
    public int add(int a, int b) {
        return a + b;
    }

    public int add(int a, int b, int c) {  // Different parameters
        return a + b + c;
    }

    public double add(double a, double b) {  // Different types
        return a + b;
    }
}
```

### Method Overriding

**Same method name, SAME parameters** (in parent and child)

```java
public class Animal {
    public void makeSound() {
        System.out.println("Generic sound");
    }
}

public class Dog extends Animal {
    @Override
    public void makeSound() {  // Same signature
        System.out.println("Woof!");
    }
}
```

### Comparison Table

| Feature     | Overloading           | Overriding                  |
| ----------- | --------------------- | --------------------------- |
| Where       | Same class            | Parent and child            |
| Parameters  | Must be different     | Must be same                |
| Return type | Can be different      | Must be same (or covariant) |
| Keyword     | None                  | @Override                   |
| Purpose     | Multiple ways to call | Change parent behavior      |

---

## 12. Complete Example: Shape Hierarchy

### Real-World Application

```java
public abstract class Shape {
    private String color;

    public Shape(String color) {
        this.color = color;
    }

    public String getColor() {
        return color;
    }

    // Abstract: each shape calculates area differently
    public abstract double calculateArea();

    // Concrete: all shapes display the same way
    public void display() {
        System.out.println("Shape: " + getClass().getSimpleName());
        System.out.println("Color: " + color);
        System.out.println("Area: " + calculateArea());
    }
}

public class Circle extends Shape {
    private double radius;

    public Circle(String color, double radius) {
        super(color);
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

    @Override
    public double calculateArea() {
        return width * height;
    }
}

// Usage
public class Main {
    public static void main(String[] args) {
        Shape[] shapes = {
            new Circle("Red", 5.0),
            new Rectangle("Blue", 4.0, 6.0),
            new Circle("Green", 3.0)
        };

        // Polymorphism in action!
        for (Shape shape : shapes) {
            shape.display();
            System.out.println();
        }
    }
}
```

---

## 13. 🧹 Clean Code with Inheritance

### Best Practice 1: Favor Composition Over Inheritance

**Bad (Inheritance overuse):**

```java
class Employee extends Person {
    // Problem: Employee IS-A Person (makes sense)
}

class Customer extends Person {
    // OK: Customer IS-A Person
}

class Order extends Customer {
    // ❌ BAD: Order IS-A Customer? No! Order HAS-A Customer
}
```

**Good (Composition):**

```java
class Order {
    private Customer customer;  // ✅ Order HAS-A Customer
    private List<Product> products;
}
```

### Best Practice 2: Keep Hierarchies Shallow

**Bad:**

```java
Animal → Mammal → Carnivore → Feline → Cat → HouseCat → PersianCat
// Too deep! Hard to understand and maintain
```

**Good:**

```java
Animal → Cat
// Simple and clear
```

**Rule of thumb:** Maximum 2-3 levels of inheritance

### Best Practice 3: Use @Override Annotation

```java
// ❌ Bad: Easy to make typos
public void makesound() {  // Typo! Won't override
    System.out.println("Woof");
}

// ✅ Good: Compiler catches errors
@Override
public void makeSound() {  // Compiler verifies this overrides parent
    System.out.println("Woof");
}
```

### Best Practice 4: Don't Expose Implementation Details

```java
// ❌ Bad
public class Dog extends Animal {
    public ArrayList<String> favoriteToys;  // Public implementation detail
}

// ✅ Good
public class Dog extends Animal {
    private ArrayList<String> favoriteToys;  // Private

    public void addToy(String toy) {  // Controlled access
        favoriteToys.add(toy);
    }
}
```

### Best Practice 5: Liskov Substitution Principle

**Rule:** Child class should be usable wherever parent class is expected.

```java
// ✅ Good: Dog can be used anywhere Animal is expected
public void feedAnimal(Animal animal) {
    animal.eat();  // Works for Dog, Cat, Bird
}

Dog myDog = new Dog("Max", 3);
feedAnimal(myDog);  // ✅ Works perfectly
```

---

## 14. Common Mistakes to Avoid

### Mistake 1: Forgetting super() in Constructor

```java
// ❌ Wrong
public class Dog extends Animal {
    public Dog(String name, int age) {
        // No super() - won't compile if parent has no default constructor
        this.name = name;  // Error: name is private in parent
    }
}

// ✅ Correct
public class Dog extends Animal {
    public Dog(String name, int age) {
        super(name, age);  // Call parent constructor
    }
}
```

### Mistake 2: Trying to Override Private Methods

```java
public class Animal {
    private void makeSound() {  // Private!
        System.out.println("Generic");
    }
}

public class Dog extends Animal {
    @Override  // ❌ Error: Can't override private method
    private void makeSound() {
        System.out.println("Woof");
    }
}
```

### Mistake 3: Changing Method Signature When Overriding

```java
public class Animal {
    public void eat(String food) { }
}

public class Dog extends Animal {
    @Override
    public void eat(String food, int amount) {  // ❌ Different parameters - this is OVERLOADING, not OVERRIDING
    }
}
```

### Mistake 4: Not Implementing All Abstract Methods

```java
public abstract class Animal {
    public abstract void makeSound();
    public abstract void move();
}

public class Dog extends Animal {
    @Override
    public void makeSound() {
        System.out.println("Woof");
    }
    // ❌ Error: Forgot to implement move()
}
```

---

## 15. Comparison with Python and C++

### Inheritance Syntax

**Java:**

```java
public class Dog extends Animal {
    // Implementation
}
```

**Python:**

```python
class Dog(Animal):
    # Implementation
```

**C++:**

```cpp
class Dog : public Animal {
    // Implementation
};
```

### Multiple Inheritance

**Java:** ❌ No multiple inheritance of classes, ✅ Multiple interfaces

```java
class Duck extends Animal implements Flyable, Swimmable {
}
```

**Python:** ✅ Multiple inheritance allowed

```python
class Duck(Animal, Flyable, Swimmable):
    pass
```

**C++:** ✅ Multiple inheritance allowed

```cpp
class Duck : public Animal, public Flyable, public Swimmable {
};
```

### Abstract Classes

**Java:**

```java
public abstract class Animal {
    public abstract void makeSound();
}
```

**Python:**

```python
from abc import ABC, abstractmethod

class Animal(ABC):
    @abstractmethod
    def make_sound(self):
        pass
```

**C++:**

```cpp
class Animal {
public:
    virtual void makeSound() = 0;  // Pure virtual
};
```

---

## 16. Key Takeaways 🎯

### Remember These Points:

1. **Inheritance** = Code reuse, IS-A relationship
2. **extends** = Inherit from ONE parent class
3. **super** = Access parent constructor/methods
4. **@Override** = Change parent method behavior
5. **Abstract class** = Cannot instantiate, can have concrete methods
6. **Interface** = Contract, can have abstract, default, and static methods
7. **Polymorphism** = Same call, different behavior based on object type
8. **final** = Prevents modification (variables), overriding (methods), or extension (classes)

### Decision Tree:

```
Do classes share common code?
├─ YES → Use Abstract Class
│   └─ Can objects of this class exist alone?
│       ├─ NO → Abstract class
│       └─ YES → Concrete class
│
└─ NO → Use Interface
    └─ Need to define capabilities multiple classes can have
```

---

## 17. Practice Exercise Ideas

To solidify your understanding, try creating:

### Exercise 1: Vehicle Hierarchy

- Create abstract class `Vehicle`
- Subclasses: `Car`, `Motorcycle`, `Truck`
- Each with specific behaviors
- Use polymorphism to process all vehicles

### Exercise 2: Employee System

- Abstract class `Employee`
- Subclasses: `Manager`, `Developer`, `Intern`
- Method `calculateSalary()` - different for each type
- Interface `Trainable` - only some employees are trainable

### Exercise 3: Shape Calculator

- Abstract class `Shape` with `calculateArea()`
- Implement: `Circle`, `Rectangle`, `Triangle`
- Store all shapes in array
- Calculate total area using polymorphism

---

## 18. Summary Diagram

```
        Animal (Abstract)
        /     |     \
       /      |      \
    Dog      Cat    Bird
     |              /  \
  GuideDog      Parrot Eagle

  Interfaces:
  - Trainable (Dog, Parrot)
  - Flyable (Bird)
  - Swimmable (Duck extends Bird)
```

---

**Congratulations! You now understand Inheritance and Polymorphism - two of the most powerful concepts in Object-Oriented Programming!** 🎉

**Next steps:**

1. Practice with the exercises
2. Try refactoring your previous projects to use inheritance
3. Think about real-world hierarchies you can model

**Remember:** Good inheritance design makes code reusable, maintainable, and elegant! 🚀
