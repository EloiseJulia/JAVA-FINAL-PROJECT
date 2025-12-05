# J03 2: Primitive Types, Wrapper Objects & Control Structures

## Understanding Java's Type System

---

## Learning Objectives

By the end of this lecture, you will understand:

- What primitive types are and why Java has them
- What wrapper objects are and when to use them
- The difference between primitives and objects in Java
- What control structures Java offers and their purpose

---

## Part 1: Primitive Types - The Foundation

### What Are Primitive Types?

**Primitive types** are Java's basic data types that are **not objects**. They are built directly into the language.

**Why do they exist?**

- **Performance**: Stored directly in memory (stack), not on heap
- **Efficiency**: No object overhead (no methods, no metadata)
- **Simplicity**: Direct value storage, like in C++

**Key Difference from Python:**

- Python: Everything is an object (`int`, `float`, `bool` are all objects)
- Java: Primitives are NOT objects (performance trade-off)

---

### The 8 Primitive Types

Java has exactly **8 primitive types**, grouped into categories:

#### Integer Types

- `byte` - 8 bits, range: -128 to 127
- `short` - 16 bits, range: -32,768 to 32,767
- `int` - 32 bits, range: ~-2 billion to ~2 billion (most common)
- `long` - 64 bits, range: very large numbers

**Purpose:** Different memory sizes for different needs. Use `int` by default.

#### Floating-Point Types

- `float` - 32 bits, single precision (6-7 decimal digits)
- `double` - 64 bits, double precision (15-16 decimal digits, most common)

**Purpose:** Decimal numbers. Use `double` by default.

#### Other Types

- `char` - 16 bits, single Unicode character
- `boolean` - true or false (size JVM-dependent)

**Purpose:** Characters and logical values.

---

### Primitive Types vs C++ vs Python

| Feature      | Java Primitives | C++ Primitives     | Python                   |
| ------------ | --------------- | ------------------ | ------------------------ |
| Are objects? | No              | No                 | Yes                      |
| Fixed size?  | Yes             | Platform-dependent | No (arbitrary precision) |
| Can be null? | No              | No                 | N/A                      |
| Performance  | Fast            | Fast               | Slower                   |
| Methods?     | No              | No                 | Yes                      |

**Important:** Primitives **cannot be null** in Java. They always have a default value.

---

## Part 2: Wrapper Objects - Bridging Two Worlds

### What Are Wrapper Objects?

**Wrapper classes** are object versions of primitive types. Each primitive has a corresponding wrapper class:

| Primitive | Wrapper Class |
| --------- | ------------- |
| `byte`    | `Byte`        |
| `short`   | `Short`       |
| `int`     | `Integer`     |
| `long`    | `Long`        |
| `float`   | `Float`       |
| `double`  | `Double`      |
| `char`    | `Character`   |
| `boolean` | `Boolean`     |

**Notice:** Wrapper names are capitalized (they are classes, not primitives).

---

### Why Do We Need Wrappers?

Wrapper objects exist because **Java collections only work with objects, not primitives**.

**Problem without wrappers:**

```java
// This does NOT work - ArrayList needs objects
ArrayList<int> numbers;  // ❌ COMPILATION ERROR
```

**Solution with wrappers:**

```java
// This works - Integer is an object
ArrayList<Integer> numbers;  // ✅ CORRECT
```

**When to use wrappers:**

1. **Collections** - ArrayList, HashMap, etc. require objects
2. **Null values** - When you need to represent "no value"
3. **Utility methods** - Wrappers provide useful methods (parsing, conversion)
4. **Generics** - Type parameters must be objects

**When to use primitives:**

- Default choice for better performance
- Local variables, method parameters
- When null is not needed

---

### Boxing and Unboxing

**Boxing** = Converting primitive → wrapper object
**Unboxing** = Converting wrapper object → primitive

**In Java, this happens automatically** (called "autoboxing"):

```java
// Autoboxing: int → Integer
Integer num = 42;  // Compiler automatically boxes

// Unboxing: Integer → int
int value = num;   // Compiler automatically unboxes
```

**Why this matters:**

- Convenient: You can mix primitives and wrappers
- Performance cost: Boxing/unboxing creates objects (slower)
- Null danger: Unboxing a null wrapper causes `NullPointerException`

---

### Wrapper Objects - Key Properties

**Immutable:**

- Once created, wrapper values cannot be changed
- Similar to String immutability

**Have useful methods:**

- `Integer.parseInt("123")` - parse String to int
- `Double.toString(3.14)` - convert to String
- `Character.isDigit('5')` - check if character is digit
- `Integer.MAX_VALUE` - get maximum int value

**Can be null:**

```java
Integer num = null;  // ✅ Valid (wrapper is an object)
int value = null;    // ❌ ERROR (primitives cannot be null)
```

---

## Part 3: Control Structures - Flow Control

### What Are Control Structures?

**Control structures** determine the order in which code executes. They control the **flow** of your program.

**Three categories:**

1. **Sequential** - Default: top to bottom
2. **Selection** - Choose between paths (if, switch)
3. **Iteration** - Repeat code (loops)

Since you know Python and C++, these concepts are familiar. Java's syntax is similar to C++.

---

### Selection Structures - Making Decisions

#### if-else Statement

**Purpose:** Execute code based on a condition (boolean expression).

**Structure:**

- `if (condition)` - single branch
- `if-else` - two branches
- `if-else if-else` - multiple branches

**Key point:** Condition must be boolean (unlike Python's truthy/falsy values).

```java
// In Python, this works:
if (5):  # Any non-zero is truthy

// In Java, this does NOT work:
if (5)   // ❌ ERROR: int is not boolean
```

---

#### switch Statement

**Purpose:** Select one path among many based on a value.

**When to use:**

- Multiple fixed values to check
- Cleaner than many if-else statements
- Good for enums, integers, strings

**Types of switch:**

1. **Classic switch** (old style with `break`)
2. **Switch expressions** (Java 12+, modern style with `→`)

**Important:**

- Can switch on: `int`, `String`, `enum`, `char` (and their wrappers)
- Cannot switch on: `double`, `float`, `long`, `boolean`

---

### Iteration Structures - Loops

#### Three Types of Loops

**1. while loop**

- **Purpose:** Repeat while condition is true
- **Use when:** Number of iterations unknown
- Check condition **before** each iteration

**2. do-while loop**

- **Purpose:** Repeat while condition is true, but **at least once**
- **Use when:** Must execute body at least one time
- Check condition **after** each iteration

**3. for loop**

- **Purpose:** Repeat a specific number of times
- **Use when:** Number of iterations known
- Has initialization, condition, and update in one line

**4. Enhanced for loop (for-each)**

- **Purpose:** Iterate through all elements in a collection/array
- **Use when:** Need every element, no index required
- Cleaner syntax, less error-prone

---

### Loop Control Statements

**Three keywords to control loop behavior:**

**1. break**

- **Purpose:** Exit loop immediately
- Jumps to first statement after loop

**2. continue**

- **Purpose:** Skip rest of current iteration
- Jumps to next iteration

**3. return**

- **Purpose:** Exit entire method
- Also exits any loops

---

### Control Flow - Comparison Across Languages

| Feature          | Java                 | C++          | Python                 |
| ---------------- | -------------------- | ------------ | ---------------------- |
| if syntax        | `if (cond)`          | `if (cond)`  | `if cond:`             |
| Boolean required | Yes                  | No (0=false) | No (truthy)            |
| switch/case      | Yes                  | Yes          | No (use if/elif)       |
| for-each loop    | Yes                  | Yes (range)  | Yes                    |
| Braces required  | No (but recommended) | No           | N/A (uses indentation) |

**Best practice in Java:** Always use braces `{}` even for single statements (prevents errors).

---

## Part 4: Type Conversions - Moving Between Types

### What Is Type Conversion?

**Type conversion** (casting) = Converting a value from one type to another.

**Two categories:**

1. **Widening** (implicit, automatic, safe)
2. **Narrowing** (explicit, manual, may lose data)

---

### Widening Conversion (Implicit)

**Purpose:** Convert smaller type → larger type automatically.

**Safe because:** No data loss possible.

**Order of widening:**

```
byte → short → int → long → float → double
       char → int
```

**Happens automatically:**

- Compiler does it for you
- No cast syntax needed
- Always safe

---

### Narrowing Conversion (Explicit)

**Purpose:** Convert larger type → smaller type.

**Dangerous because:** May lose data or precision.

**Requires explicit cast:**

- Must use cast syntax: `(targetType) value`
- Compiler won't do it automatically
- You take responsibility for potential data loss

**Also required for:**

- Wrapper → primitive (when not autoboxed)
- Object types (downcasting in inheritance)

---

### String Conversions

**Primitive/Wrapper → String:**

- Concatenation with `+` (automatic)
- `String.valueOf(value)` (explicit)
- Wrapper `.toString()` method

**String → Primitive:**

- Wrapper parse methods: `Integer.parseInt()`, `Double.parseDouble()`
- Can throw `NumberFormatException` if String is invalid
- Must handle errors appropriately

---

## Part 5: Key Takeaways & When to Use What

### Primitives vs Wrappers - Decision Guide

**Use primitives when:**

- ✅ Default choice (better performance)
- ✅ Local variables, method parameters
- ✅ Math operations
- ✅ Null is not needed

**Use wrappers when:**

- ✅ Collections (ArrayList, HashMap, etc.)
- ✅ Need null to represent "no value"
- ✅ Need utility methods (parsing, conversion)
- ✅ Working with generics

---

### Control Structures - Decision Guide

**if-else:**

- Use for: Boolean conditions, complex logic
- Best when: Few branches (2-3)

**switch:**

- Use for: Fixed value matching, enums
- Best when: Many branches (4+)
- Modern style (`→`) preferred

**while:**

- Use for: Unknown iterations
- Best when: Condition may never be true

**do-while:**

- Use for: Must execute at least once
- Best when: Input validation

**for:**

- Use for: Known iteration count
- Best when: Need index/counter

**for-each:**

- Use for: Iterating all elements
- Best when: Don't need index

---

### Common Patterns

**Input validation:**

```
Use do-while (must ask at least once)
```

**Menu systems:**

```
Use while(true) with switch
```

**Processing collections:**

```
Use for-each (cleanest)
```

**Counting/indexing:**

```
Use traditional for
```

---

## Summary

### Primitives

- **What:** Basic types built into Java (8 types)
- **Why:** Performance and efficiency
- **When:** Default choice, cannot be null

### Wrappers

- **What:** Object versions of primitives
- **Why:** Work with collections, allow null
- **When:** Collections, generics, need null

### Control Structures

- **What:** Statements that control program flow
- **Why:** Make decisions and repeat code
- **When:** Selection (if/switch), iteration (loops)

### Type Conversion

- **What:** Converting between types
- **Why:** Different types for different purposes
- **When:** Widening (automatic), Narrowing (explicit)

---

## Next Steps

In the next lab, you will:

- Practice choosing primitives vs wrappers
- Use all control structures in real problems
- Handle type conversions safely
- Deal with edge cases (null, overflow, parsing errors)

**Remember:** The concepts are familiar from C++/Python. Focus on Java's specific syntax and rules.
