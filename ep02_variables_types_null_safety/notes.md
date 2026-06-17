# Episode 2 — Variables, Types & Null Safety

**Series:** Kotlin from Scratch
**Channel:** The Debugger Diary
**Prerequisites:** Episode 1 (Setup & Hello World)

---

## Episode Overview

Kotlin's type system is its most distinctive feature relative to Java, Python, and C++. This episode covers everything about variables and types — including Kotlin's null safety model, which eliminates an entire class of runtime crashes at the compiler level. By the end you will understand when to use `val` vs `var`, how type inference works, and how to handle nullable values correctly using `?.`, `?:`, `!!`, and `let`.

---

## Section 1: `val` vs `var`

Kotlin has two ways to declare a variable:

```kotlin
val name = "Alice"   // immutable reference — cannot be reassigned
var age  = 30        // mutable reference — can be reassigned
```

### `val` — value (immutable)

Once assigned, a `val` cannot be reassigned. This is similar to `final` in Java or `const` in JavaScript (for primitive bindings).

```kotlin
val pi = 3.14159
pi = 3.0  // Compile error: Val cannot be reassigned
```

`val` does NOT mean the object itself is immutable — it means the **reference** cannot change. A `val` pointing to a mutable list can still have elements added to it:

```kotlin
val numbers = mutableListOf(1, 2, 3)
numbers.add(4)  // Fine — we're mutating the list, not reassigning the variable
numbers = mutableListOf()  // Compile error — reassignment of val
```

### `var` — variable (mutable)

```kotlin
var score = 0
score = 10   // Fine
score += 5   // Fine
```

### Style guide recommendation

Prefer `val` by default. Only use `var` when you genuinely need to reassign the variable. Immutable references make code easier to reason about and prevent accidental reassignment bugs.

---

## Section 2: Type Inference

Kotlin is statically typed but you rarely write types explicitly — the compiler infers them from the right-hand side of the assignment.

```kotlin
val message = "Hello"      // inferred as String
val count   = 42           // inferred as Int
val ratio   = 3.14         // inferred as Double
val flag    = true         // inferred as Boolean
val letter  = 'K'          // inferred as Char
```

You can write the type explicitly when it helps readability or when you need a different type than what would be inferred:

```kotlin
val score: Int    = 100
val ratio: Float  = 3.14f   // Float literal needs the 'f' suffix
val big: Long     = 10_000_000_000L  // Long literal needs 'L' suffix
```

Underscore separators in numeric literals are purely visual — `10_000_000` is the same as `10000000`.

### Built-in types

| Kotlin type | Java equivalent | Size |
|---|---|---|
| `Int` | `int` / `Integer` | 32-bit |
| `Long` | `long` / `Long` | 64-bit |
| `Double` | `double` / `Double` | 64-bit IEEE 754 |
| `Float` | `float` / `Float` | 32-bit IEEE 754 |
| `Boolean` | `boolean` / `Boolean` | true/false |
| `Char` | `char` / `Character` | 16-bit Unicode |
| `String` | `String` | immutable sequence of Chars |
| `Byte` | `byte` / `Byte` | 8-bit |

In Kotlin, these are all objects — there is no primitive/object distinction in the source language. The compiler automatically uses JVM primitives under the hood wherever possible for performance.

---

## Section 3: Strings

Strings in Kotlin are immutable sequences of characters.

```kotlin
val greeting = "Hello, World!"

// Length
println(greeting.length)         // 13

// Access character
println(greeting[0])             // H

// Substring
println(greeting.substring(7))   // World!
println(greeting.substring(0, 5))// Hello

// Checks
println(greeting.startsWith("Hello"))  // true
println(greeting.contains("World"))    // true

// Transformation
println(greeting.uppercase())          // HELLO, WORLD!
println(greeting.lowercase())          // hello, world!
println(greeting.replace("World", "Kotlin"))  // Hello, Kotlin!

// Split
val parts = greeting.split(", ")
println(parts)  // [Hello, World!]
```

### Multi-line strings (triple quotes)

```kotlin
val poem = """
    Roses are red,
    Violets are blue,
    Kotlin is concise,
    And null-safe too.
""".trimIndent()

println(poem)
```

`trimIndent()` removes the common leading whitespace, so the string aligns to the left edge regardless of how it is indented in source code.

---

## Section 4: Null Safety — The Problem

In Java, Python, and many other languages, any reference can be `null`. This leads to the infamous `NullPointerException` (NPE) — the most common runtime crash in Java programs.

```java
// Java — this compiles, but may crash at runtime
String name = null;
System.out.println(name.length());  // NullPointerException!
```

Kotlin's solution: **non-nullable and nullable types are distinct at the type level.**

---

## Section 5: Nullable Types (`?`)

In Kotlin, a type without `?` **cannot** hold null:

```kotlin
var name: String = "Alice"
name = null  // Compile error: Null can not be a value of a non-null type String
```

To allow null, add `?` to the type:

```kotlin
var name: String? = "Alice"
name = null  // Fine — String? can hold null
```

The `?` is part of the type. `String` and `String?` are two different types. The compiler tracks which variables are nullable and which are not — and refuses to compile code that would cause an NPE.

```kotlin
var name: String? = "Alice"
println(name.length)  // Compile error: Only safe (?.) or non-null asserted (!!.) calls
                      // are allowed on nullable receivers of type String?
```

You have four options when working with a nullable value.

---

## Section 6: Safe Call (`?.`)

The safe call operator applies an operation only if the value is non-null. If the value is null, the result is null instead of crashing.

```kotlin
var name: String? = "Alice"
println(name?.length)  // 5

name = null
println(name?.length)  // null (no crash)
```

Safe calls can be chained:

```kotlin
data class Address(val city: String?)
data class User(val address: Address?)

val user: User? = null
println(user?.address?.city)  // null — short-circuits at the first null
```

Each `?.` in the chain only evaluates the next part if the previous result was non-null.

---

## Section 7: Elvis Operator (`?:`)

The Elvis operator provides a default value when an expression is null:

```kotlin
val name: String? = null
val display = name ?: "Anonymous"  // if name is null, use "Anonymous"
println(display)  // Anonymous

val length = name?.length ?: 0    // if name?.length is null, use 0
println(length)  // 0
```

The name comes from the `?:` symbol looking like Elvis Presley's hairdo sideways.

Elvis is especially useful for early returns and default fallbacks:

```kotlin
fun getCity(user: User?): String {
    val city = user?.address?.city ?: return "Unknown"
    return city
}
```

If any link in the chain is null, we return early with `"Unknown"`. If we reach `city`, it is guaranteed non-null.

---

## Section 8: Non-null Assertion (`!!`)

`!!` tells the compiler "I know this is not null — trust me." If you are wrong, you get a `NullPointerException` at runtime.

```kotlin
var name: String? = "Alice"
println(name!!.length)  // 5

name = null
println(name!!.length)  // NullPointerException at runtime!
```

**Use `!!` sparingly.** It defeats the purpose of Kotlin's null safety. Legitimate uses:
- Test code where you control the data and know it won't be null
- Interop with Java code that doesn't have null annotations
- After an explicit null check that the compiler cannot track

If you find yourself using `!!` frequently in production code, that is a sign to rethink the design.

---

## Section 9: Smart Casts

After a null check, the Kotlin compiler knows a nullable variable is non-null within that branch and automatically treats it as the non-nullable type — this is a **smart cast**.

```kotlin
fun printLength(name: String?) {
    if (name != null) {
        // Inside here, name is smart-cast to String (non-nullable)
        println(name.length)  // No ?. needed
    }
}
```

Smart casts also work with `is` type checks:

```kotlin
fun describe(obj: Any) {
    if (obj is String) {
        println("String of length ${obj.length}")  // obj is smart-cast to String here
    } else if (obj is Int) {
        println("Int: ${obj + 1}")  // obj is smart-cast to Int here
    }
}
```

---

## Section 10: `let` — Run a Block If Not Null

`let` executes a lambda only if the receiver is non-null, passing the non-null value as the lambda parameter (accessible as `it`):

```kotlin
val name: String? = "Alice"
name?.let {
    // 'it' is String (non-nullable) here
    println("Hello, $it!")
    println("Length: ${it.length}")
}
```

If `name` is null, the `let` block does not execute:

```kotlin
val name: String? = null
name?.let { println("This will not print") }
// No output, no crash
```

`let` is useful when you need to do multiple things with a nullable value and don't want to repeat `?.` on every access:

```kotlin
user?.address?.city?.let { city ->
    println("City: $city")
    println("Length: ${city.length}")
    // city is guaranteed non-null inside here
}
```

---

## Section 11: Putting It Together — Demo

```kotlin
data class Address(val street: String, val city: String?)
data class User(val name: String, val email: String?, val address: Address?)

fun describeUser(user: User?) {
    if (user == null) {
        println("No user provided.")
        return
    }

    // Smart cast: user is now User (non-nullable)
    println("Name: ${user.name}")

    // Safe call + Elvis: email may be null
    val email = user.email ?: "no email on file"
    println("Email: $email")

    // Chained safe calls + let
    user.address?.city?.let { city ->
        println("City: $city")
    } ?: println("City: unknown")
}

fun main() {
    val alice = User(
        name = "Alice",
        email = "alice@example.com",
        address = Address("123 Main St", "Springfield")
    )

    val bob = User(
        name = "Bob",
        email = null,
        address = Address("456 Oak Ave", null)
    )

    describeUser(alice)
    println("---")
    describeUser(bob)
    println("---")
    describeUser(null)
}
```

Expected output:
```
Name: Alice
Email: alice@example.com
City: Springfield
---
Name: Bob
Email: no email on file
City: unknown
---
No user provided.
```

---

## Key Takeaways

- `val` = immutable reference; `var` = mutable reference. Prefer `val`.
- Kotlin infers types — write explicit types only when needed for clarity
- `String` cannot hold null; `String?` can — different types, not a flag
- `?.` — safe call: evaluates to null instead of crashing
- `?:` — Elvis: provides a default when left side is null
- `!!` — non-null assertion: throws NPE if null; use sparingly
- Smart casts: after a null check, the compiler knows the variable is non-null
- `?.let { }` — runs a block only when non-null; `it` is the non-null value

---

## Common Errors

| Error | Cause | Fix |
|---|---|---|
| `Val cannot be reassigned` | Trying to reassign a `val` | Change to `var` or restructure the logic |
| `Null can not be a value of a non-null type` | Assigning null to a non-nullable variable | Change type to `String?` or remove the null assignment |
| `Only safe (?.) or non-null asserted (!!.) calls allowed` | Calling a method on a nullable without null handling | Use `?.`, `?:`, `!!`, or a null check |
| `NullPointerException` at runtime | Using `!!` on a null value | Replace `!!` with `?.` or add a proper null check |

---

## Further Reading

- kotlinlang.org/docs/null-safety — official null safety guide
- kotlinlang.org/docs/basic-types — all Kotlin basic types
- Episode 3: Functions & Lambdas — default parameters, higher-order functions, extension functions
