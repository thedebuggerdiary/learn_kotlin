---
marp: true
theme: default
paginate: true
backgroundColor: #ffffff
---

# Variables, Types & Null Safety
### Episode 2 — Kotlin from Scratch
**The Debugger Diary**

---

# `val` vs `var`

```kotlin
val name = "Alice"   // immutable — cannot be reassigned
var age  = 30        // mutable — can be reassigned
```

```kotlin
val pi = 3.14159
pi = 3.0  // Compile error: Val cannot be reassigned
```

```kotlin
var score = 0
score = 10   // Fine
score += 5   // Fine
```

**Rule of thumb:** start with `val`; switch to `var` only when you need to reassign.

---

# Type Inference

Kotlin is statically typed — but you rarely write the type.

```kotlin
val message = "Hello"      // String
val count   = 42           // Int
val ratio   = 3.14         // Double
val flag    = true         // Boolean
val letter  = 'K'          // Char
```

Write the type explicitly when it clarifies intent or selects a different type:

```kotlin
val score: Int   = 100
val big: Long    = 10_000_000_000L
val ratio: Float = 3.14f
```

Underscores in number literals are visual only — `10_000_000 == 10000000`.

---

# Built-in Types

| Kotlin | Java equivalent | Size |
|---|---|---|
| `Int` | `int` | 32-bit |
| `Long` | `long` | 64-bit |
| `Double` | `double` | 64-bit |
| `Float` | `float` | 32-bit |
| `Boolean` | `boolean` | true/false |
| `Char` | `char` | 16-bit |
| `String` | `String` | immutable |

All Kotlin types are objects in source. The compiler uses JVM primitives automatically.

---

# The Problem With Null

In Java (and Python, C++…):

```java
String name = null;
System.out.println(name.length());
// NullPointerException at runtime!
```

Any reference can be null. You find out at runtime. Kotlin eliminates this.

---

# Nullable Types (`?`)

```kotlin
var name: String = "Alice"
name = null  // Compile error — String cannot hold null
```

```kotlin
var name: String? = "Alice"
name = null  // Fine — String? can hold null
```

`String` and `String?` are **different types**. The `?` is not a flag — it is part of the type.

```kotlin
var name: String? = "Alice"
println(name.length)
// Compile error: Only safe (?.) calls are allowed on nullable receivers
```

---

# Safe Call (`?.`)

Apply an operation only if the value is non-null. Returns `null` otherwise.

```kotlin
var name: String? = "Alice"
println(name?.length)   // 5

name = null
println(name?.length)   // null  (no crash)
```

Chaining works too:

```kotlin
user?.address?.city   // null if any link is null
```

---

# Elvis Operator (`?:`)

Provide a default value when the left side is null.

```kotlin
val name: String? = null
val display = name ?: "Anonymous"
println(display)   // Anonymous

val length = name?.length ?: 0
println(length)    // 0
```

Combine with early return:

```kotlin
fun getCity(user: User?): String {
    val city = user?.address?.city ?: return "Unknown"
    return city
}
```

---

# Non-null Assertion (`!!`)

"I know this is not null — trust me."

```kotlin
var name: String? = "Alice"
println(name!!.length)   // 5

name = null
println(name!!.length)   // NullPointerException at runtime!
```

Use `!!` **sparingly** — it defeats null safety.
Legitimate uses: test code, Java interop, post-check that the compiler can't track.

---

# Smart Casts

After a null check, the compiler treats a nullable as non-nullable automatically.

```kotlin
fun printLength(name: String?) {
    if (name != null) {
        println(name.length)  // name is smart-cast to String here — no ?. needed
    }
}
```

Works with `is` type checks too:

```kotlin
fun describe(obj: Any) {
    if (obj is String) {
        println(obj.length)  // smart-cast to String
    }
}
```

---

# `let` — Run a Block If Not Null

```kotlin
val name: String? = "Alice"
name?.let {
    println("Hello, $it!")    // it = non-null String
    println("Length: ${it.length}")
}
```

If `name` is null, the block does not run:

```kotlin
val name: String? = null
name?.let { println("won't print") }
// No output, no crash
```

Useful when you need multiple operations on a nullable.

---

# Putting It Together

```kotlin
fun describeUser(user: User?) {
    if (user == null) { println("No user."); return }

    println("Name: ${user.name}")                         // smart cast
    val email = user.email ?: "no email on file"          // Elvis
    println("Email: $email")

    user.address?.city?.let { city ->                     // safe call + let
        println("City: $city")
    } ?: println("City: unknown")                         // Elvis on let result
}
```

```
Name: Alice
Email: alice@example.com
City: Springfield
```

---

# Key Takeaways

- `val` = immutable reference; `var` = mutable. **Default to `val`.**
- Type inference — write types only when needed
- `String` ≠ `String?` — different types at compile time
- `?.` — safe call: null instead of crash
- `?:` — Elvis: default when null
- `!!` — non-null assert: NPE if wrong; use rarely
- Smart casts — free null check after an `if`
- `?.let { }` — block only runs when non-null

---

# What's Next — Episode 3

**Functions & Lambdas**

- `fun` — default parameters and named arguments
- Single-expression functions
- Higher-order functions — passing functions as arguments
- Lambdas and the `it` shorthand
- Extension functions — add methods to existing classes

**The Debugger Diary** — Kotlin from Scratch
_"Understand the tools, not just the syntax."_
