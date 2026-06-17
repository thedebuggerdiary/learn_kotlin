# Episode 3 — Functions & Lambdas

**Series:** Kotlin from Scratch
**Channel:** The Debugger Diary
**Prerequisites:** Episode 2 (Variables, Types & Null Safety)

---

## Episode Overview

Functions are the building block of every Kotlin program. This episode covers everything from basic function syntax to the features that make Kotlin functions powerful: default parameters, named arguments, single-expression functions, higher-order functions, lambdas, and extension functions. By the end you will understand how Kotlin's functional features reduce boilerplate and enable expressive, readable code.

---

## Section 1: Basic Function Syntax

```kotlin
fun greet(name: String): String {
    return "Hello, $name!"
}

fun main() {
    println(greet("Alice"))  // Hello, Alice!
}
```

The anatomy of a Kotlin function:
- `fun` — keyword
- `greet` — name
- `(name: String)` — parameter list: name first, type second (the reverse of Java/C)
- `: String` — return type (after the closing paren, preceded by `:`)
- `{ ... }` — body
- `return` — returns a value

**Functions that return nothing:**
Use `Unit` as the return type (or omit it entirely — `Unit` is the default):

```kotlin
fun printGreeting(name: String): Unit {
    println("Hello, $name!")
}

// Equivalent — Unit is omitted:
fun printGreeting(name: String) {
    println("Hello, $name!")
}
```

`Unit` is Kotlin's equivalent of Java's `void` — but unlike `void`, `Unit` is an actual type, which matters when working with generics and lambdas.

---

## Section 2: Default Parameters

Kotlin functions can have default values for parameters, eliminating the need for overloaded functions:

```kotlin
fun greet(name: String, greeting: String = "Hello") {
    println("$greeting, $name!")
}

greet("Alice")              // Hello, Alice!
greet("Bob", "Hi")          // Hi, Bob!
greet("Carol", "Bonjour")   // Bonjour, Carol!
```

Parameters with defaults must come after parameters without defaults (unless you use named arguments — see Section 3).

**Replacing Java method overloads:**

```java
// Java — three overloads to achieve the same thing
void greet(String name) { greet(name, "Hello", "!"); }
void greet(String name, String greeting) { greet(name, greeting, "!"); }
void greet(String name, String greeting, String suffix) { ... }
```

```kotlin
// Kotlin — one function
fun greet(name: String, greeting: String = "Hello", suffix: String = "!") {
    println("$greeting, $name$suffix")
}
```

---

## Section 3: Named Arguments

When calling a function, you can name the arguments. This makes calls with multiple parameters readable and lets you reorder arguments:

```kotlin
fun createUser(name: String, age: Int, email: String = "", isAdmin: Boolean = false) {
    println("$name | $age | $email | admin=$isAdmin")
}

// Without names — hard to read:
createUser("Alice", 30, "alice@example.com", true)

// With names — clear intent:
createUser(name = "Alice", age = 30, email = "alice@example.com", isAdmin = true)

// Skip optional params by naming what you need:
createUser(name = "Bob", age = 25, isAdmin = true)
```

Named arguments work especially well with boolean parameters — `createUser(..., isAdmin = true)` is far clearer than `createUser(..., true)`.

---

## Section 4: Single-Expression Functions

When a function body is a single expression, you can write it without braces and use `=` instead of `return`:

```kotlin
// Traditional form:
fun double(x: Int): Int {
    return x * 2
}

// Single-expression form:
fun double(x: Int): Int = x * 2

// Type can be inferred from the expression:
fun double(x: Int) = x * 2
```

Single-expression functions are idiomatic Kotlin. They are especially clean for small utility functions and mathematical expressions:

```kotlin
fun celsius(fahrenheit: Double) = (fahrenheit - 32) * 5 / 9
fun max(a: Int, b: Int) = if (a > b) a else b
fun isEven(n: Int) = n % 2 == 0
```

---

## Section 5: Higher-Order Functions

A **higher-order function** is a function that takes another function as a parameter or returns a function.

```kotlin
fun applyTwice(value: Int, operation: (Int) -> Int): Int {
    return operation(operation(value))
}

fun double(x: Int) = x * 2

fun main() {
    println(applyTwice(3, ::double))  // 12 — double(double(3)) = double(6) = 12
}
```

**`(Int) -> Int`** is the type of a function that takes an `Int` and returns an `Int`. The general syntax is:
```
(ParameterType1, ParameterType2, ...) -> ReturnType
```

**`::double`** is a **function reference** — a way to pass a named function where a lambda is expected.

### Why higher-order functions matter

They let you write general-purpose code that can be customized by the caller. The Kotlin standard library is built on this: `filter`, `map`, `sortedBy`, and dozens of other collection operations are all higher-order functions.

---

## Section 6: Lambdas

A **lambda** is an anonymous function — a function literal you define inline without giving it a name.

```kotlin
// Named function:
fun double(x: Int): Int = x * 2

// Equivalent lambda:
val double: (Int) -> Int = { x -> x * 2 }

// Call it:
println(double(5))  // 10
```

### Lambda syntax

```kotlin
{ parameter1: Type1, parameter2: Type2 -> body }
```

When the lambda takes one parameter, you can omit the parameter declaration and use `it`:

```kotlin
val double = { it * 2 }           // it is the Int parameter
val shout = { s: String -> s.uppercase() }
```

### Lambdas as function arguments

```kotlin
fun applyTwice(value: Int, operation: (Int) -> Int): Int =
    operation(operation(value))

// Pass a lambda directly:
println(applyTwice(3) { it * 2 })  // 12
```

**Trailing lambda syntax:** When the last parameter of a function is a lambda, you can move it outside the parentheses. This is the standard Kotlin style for collection operations:

```kotlin
// These are equivalent:
listOf(1, 2, 3).filter({ it > 1 })
listOf(1, 2, 3).filter { it > 1 }   // trailing lambda — preferred
```

If the lambda is the only argument, the parentheses can be omitted entirely:

```kotlin
listOf(1, 2, 3).filter { it > 1 }  // no parens
```

---

## Section 7: Lambdas in Action — Collection Operations

The Kotlin standard library's collection operations are where lambdas shine:

```kotlin
val numbers = listOf(1, 2, 3, 4, 5, 6)

// filter: keep elements where the predicate is true
val evens = numbers.filter { it % 2 == 0 }
println(evens)  // [2, 4, 6]

// map: transform each element
val doubled = numbers.map { it * 2 }
println(doubled)  // [2, 4, 6, 8, 10, 12]

// find: first element matching the predicate, or null
val firstEven = numbers.find { it % 2 == 0 }
println(firstEven)  // 2

// all: true if ALL elements satisfy the predicate
println(numbers.all { it > 0 })   // true

// any: true if ANY element satisfies the predicate
println(numbers.any { it > 5 })   // true

// count: how many elements satisfy the predicate
println(numbers.count { it % 2 == 0 })  // 3

// forEach: iterate (returns Unit)
numbers.forEach { print("$it ") }
// 1 2 3 4 5 6
```

---

## Section 8: Extension Functions

Extension functions let you add new functions to an existing class without modifying it or using inheritance. They look like member functions from the caller's perspective.

```kotlin
fun String.isPalindrome(): Boolean = this == this.reversed()

fun String.words(): List<String> = this.trim().split("\\s+".toRegex())

fun Int.factorial(): Long {
    var result = 1L
    for (i in 2..this) result *= i
    return result
}
```

Calling them:

```kotlin
println("racecar".isPalindrome())  // true
println("hello".isPalindrome())    // false

println("  Hello World  ".words())  // [Hello, World]

println(5.factorial())   // 120
println(10.factorial())  // 3628800
```

Extension functions are resolved **statically** — the compiler decides which function to call based on the variable's declared type, not the runtime type. They are compiled to regular static functions that take the receiver as the first argument.

### Extension functions on nullable types

```kotlin
fun String?.orEmpty(): String = this ?: ""

val name: String? = null
println(name.orEmpty())   // "" (empty string, no crash)
```

Note: `this` inside an extension function on a nullable type is itself nullable.

---

## Section 9: The `it` Keyword and Multi-Parameter Lambdas

When a lambda has exactly one parameter and the type can be inferred, you can use `it` instead of naming the parameter:

```kotlin
val numbers = listOf(1, 2, 3)
numbers.forEach { println(it) }   // it = each Int
```

When a lambda has multiple parameters, name them explicitly:

```kotlin
val map = mapOf("a" to 1, "b" to 2, "c" to 3)
map.forEach { key, value ->
    println("$key → $value")
}
```

If you don't need a parameter, use `_` to ignore it:

```kotlin
map.forEach { _, value ->
    println(value)
}
```

---

## Section 10: Putting It Together — Demo

```kotlin
fun String.titleCase(): String =
    split(" ").joinToString(" ") { word ->
        word.lowercase().replaceFirstChar { it.uppercase() }
    }

fun List<String>.longestWord(): String? =
    maxByOrNull { it.length }

fun processNames(names: List<String>, transform: (String) -> String): List<String> =
    names.map(transform)

fun main() {
    val names = listOf("ALICE SMITH", "bob jones", "CAROL BAKER")

    val titleCased = processNames(names) { it.titleCase() }
    println(titleCased)  // [Alice Smith, Bob Jones, Carol Baker]

    val longest = names.longestWord()
    println("Longest: $longest")  // Longest: CAROL BAKER

    val short = names.filter { it.length < 10 }.map { it.titleCase() }
    println("Short names: $short")
}
```

---

## Key Takeaways

- `fun name(param: Type): ReturnType { }` — standard function syntax
- Default parameters eliminate overloads; named arguments add clarity
- Single-expression: `fun f(x: Int) = x * 2` — concise and idiomatic
- Higher-order functions take or return functions: `(Int) -> Int` is a function type
- Lambdas: `{ x -> x * 2 }` or `{ it * 2 }` when there's one parameter
- Trailing lambda: move the last lambda argument outside the parentheses
- Extension functions: `fun String.foo() = ...` — add methods to any class
- `it` — implicit single-parameter name in lambdas

---

## Common Errors

| Error | Cause | Fix |
|---|---|---|
| `Unresolved reference: it` | Using `it` in a lambda with multiple parameters | Name all parameters explicitly |
| `None of the following functions can be called with the arguments supplied` | Lambda signature doesn't match expected function type | Check parameter count and types |
| `A 'return' expression required in a function with a block body` | Forgot `return` in a block-body function | Add `return` or switch to single-expression form with `=` |
| Extension function not found | Extension defined in wrong file/scope | Import the extension or move it to a visible scope |

---

## Further Reading

- kotlinlang.org/docs/functions — full function reference
- kotlinlang.org/docs/lambdas — lambdas and higher-order functions
- kotlinlang.org/docs/extensions — extension functions
- Episode 4: Classes, Data Classes & Sealed Classes
