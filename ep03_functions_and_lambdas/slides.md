---
marp: true
theme: default
paginate: true
backgroundColor: #ffffff
---

# Functions & Lambdas
### Episode 3 — Kotlin from Scratch
**The Debugger Diary**

---

# Basic Function Syntax

```kotlin
fun greet(name: String): String {
    return "Hello, $name!"
}
```

| Part | Meaning |
|---|---|
| `fun` | Function keyword |
| `name: String` | Parameter — name first, type second |
| `: String` | Return type |
| `return` | Returns a value |

No return type (or `: Unit`) for functions that return nothing.

---

# Default Parameters

```kotlin
fun greet(name: String, greeting: String = "Hello") {
    println("$greeting, $name!")
}

greet("Alice")            // Hello, Alice!
greet("Bob", "Hi")        // Hi, Bob!
```

Replaces Java-style overloads:

```kotlin
// One Kotlin function instead of three Java overloads
fun greet(
    name: String,
    greeting: String = "Hello",
    suffix: String = "!"
) = println("$greeting, $name$suffix")
```

---

# Named Arguments

```kotlin
fun createUser(name: String, age: Int, isAdmin: Boolean = false) { ... }

// Without names — ambiguous:
createUser("Alice", 30, true)

// With names — clear:
createUser(name = "Alice", age = 30, isAdmin = true)

// Skip optional params by name:
createUser(name = "Bob", age = 25)
```

Especially valuable for `Boolean` parameters.

---

# Single-Expression Functions

```kotlin
// Block body:
fun double(x: Int): Int {
    return x * 2
}

// Single-expression — same thing:
fun double(x: Int) = x * 2
```

Clean for small utilities:

```kotlin
fun celsius(f: Double) = (f - 32) * 5 / 9
fun max(a: Int, b: Int) = if (a > b) a else b
fun isEven(n: Int) = n % 2 == 0
```

---

# Higher-Order Functions

A function that takes another function as a parameter.

```kotlin
fun applyTwice(value: Int, operation: (Int) -> Int): Int =
    operation(operation(value))
```

`(Int) -> Int` is the type of a function that takes an Int, returns an Int.

```kotlin
fun double(x: Int) = x * 2

println(applyTwice(3, ::double))  // 12
//                    ^^^^^^^^ function reference
```

---

# Lambdas

Anonymous functions — define inline, no name needed.

```kotlin
val double: (Int) -> Int = { x -> x * 2 }
println(double(5))  // 10
```

**Single parameter → use `it`:**

```kotlin
val double = { it * 2 }
```

**Trailing lambda syntax:**

```kotlin
// These are identical:
listOf(1, 2, 3).filter({ it > 1 })
listOf(1, 2, 3).filter { it > 1 }   // preferred
```

---

# Lambdas on Collections

```kotlin
val numbers = listOf(1, 2, 3, 4, 5, 6)

numbers.filter { it % 2 == 0 }    // [2, 4, 6]
numbers.map    { it * 2 }         // [2, 4, 6, 8, 10, 12]
numbers.find   { it > 3 }         // 4
numbers.all    { it > 0 }         // true
numbers.any    { it > 5 }         // true
numbers.count  { it % 2 == 0 }    // 3
numbers.forEach { print("$it ") } // 1 2 3 4 5 6
```

These are all higher-order functions from the standard library.

---

# Extension Functions

Add new functions to existing classes — no modification needed.

```kotlin
fun String.isPalindrome(): Boolean = this == this.reversed()

fun Int.factorial(): Long {
    var result = 1L
    for (i in 2..this) result *= i
    return result
}
```

```kotlin
println("racecar".isPalindrome())  // true
println("hello".isPalindrome())    // false
println(5.factorial())             // 120
```

Looks like a member function from the caller's side.

---

# Multi-Parameter Lambdas

When there are multiple parameters, name them explicitly:

```kotlin
val map = mapOf("a" to 1, "b" to 2)

map.forEach { key, value ->
    println("$key → $value")
}
```

Use `_` to ignore a parameter:

```kotlin
map.forEach { _, value ->
    println(value)
}
```

---

# Putting It Together

```kotlin
fun String.titleCase(): String =
    split(" ").joinToString(" ") { word ->
        word.lowercase().replaceFirstChar { it.uppercase() }
    }

fun processNames(names: List<String>, transform: (String) -> String) =
    names.map(transform)

fun main() {
    val names = listOf("ALICE SMITH", "bob jones")
    val result = processNames(names) { it.titleCase() }
    println(result)  // [Alice Smith, Bob Jones]
}
```

---

# Key Takeaways

- `fun name(param: Type): ReturnType` — standard syntax
- Default params replace overloads; named args add clarity
- `fun f(x: Int) = x * 2` — single-expression, idiomatic
- `(Int) -> Int` — function type
- `{ x -> x * 2 }` or `{ it * 2 }` — lambda
- Last lambda arg → move outside parens (trailing lambda)
- `fun String.foo() = ...` — extension function
- `it` — implicit single-param name in lambdas

---

# What's Next — Episode 4

**Classes, Data Classes & Sealed Classes**

- `class` — primary constructor, properties
- `data class` — equals, hashCode, copy, destructuring for free
- `companion object` — static-like members
- `sealed class` — exhaustive when expressions
- `object` — singleton

**The Debugger Diary** — Kotlin from Scratch
_"Understand the tools, not just the syntax."_
