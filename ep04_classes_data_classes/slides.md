---
marp: true
theme: default
paginate: true
backgroundColor: #ffffff
---

# Classes, Data Classes & Sealed Classes
### Episode 4 — Kotlin from Scratch
**The Debugger Diary**

---

# Classes — Concise Constructor

```kotlin
// Java: ~15 lines including getters
// Kotlin: 1 line
class Person(val name: String, val age: Int)

val alice = Person("Alice", 30)  // No 'new' keyword
println(alice.name)   // Alice
println(alice.age)    // 30
```

Add behavior:
```kotlin
class Person(val name: String, val age: Int) {
    fun greet() = "Hi, I'm $name and I'm $age years old."
    fun isAdult() = age >= 18
}
```

---

# `init` — Constructor Validation

```kotlin
class Person(val name: String, val age: Int) {
    init {
        require(age >= 0) { "Age cannot be negative: $age" }
        require(name.isNotBlank()) { "Name cannot be blank" }
    }
}
```

`require` throws `IllegalArgumentException` if condition is false.

---

# Data Classes

```kotlin
data class Point(val x: Int, val y: Int)
```

**4 things auto-generated:**

| Generated | What it does |
|---|---|
| `equals()` | Structural equality |
| `hashCode()` | Consistent with `equals()` |
| `toString()` | `Point(x=3, y=4)` |
| `copy()` | Clone with changes |

```kotlin
val p1 = Point(3, 4)
val p2 = Point(3, 4)
println(p1 == p2)   // true — structural, not reference
println(p1)         // Point(x=3, y=4)
```

---

# `copy()` — Immutable Updates

```kotlin
val original = Point(3, 4)
val moved    = original.copy(x = 10)

println(original)  // Point(x=3, y=4)
println(moved)     // Point(x=10, y=4)
```

Instead of mutating, create a new instance with changed fields.

---

# Destructuring

Data classes auto-generate `component1()`, `component2()`, …

```kotlin
val point = Point(3, 4)
val (x, y) = point
println("x=$x, y=$y")  // x=3, y=4

// Works in for loops:
val points = listOf(Point(1, 2), Point(3, 4))
for ((x, y) in points) {
    println("($x, $y)")
}
```

---

# Sealed Classes

Restricted hierarchy — compiler knows all subclasses.

```kotlin
sealed class Shape {
    data class Circle(val radius: Double)               : Shape()
    data class Rectangle(val width: Double, val height: Double) : Shape()
    data class Triangle(val base: Double, val height: Double)   : Shape()
}
```

```kotlin
fun area(shape: Shape): Double = when (shape) {
    is Shape.Circle    -> Math.PI * shape.radius * shape.radius
    is Shape.Rectangle -> shape.width * shape.height
    is Shape.Triangle  -> 0.5 * shape.base * shape.height
    // No 'else' needed — all cases covered
}
```

---

# Why Sealed Classes Are Powerful

Adding `Shape.Pentagon` makes every exhaustive `when` a **compile error** until you handle it.

```kotlin
fun area(shape: Shape): Double = when (shape) {
    is Shape.Circle    -> ...
    is Shape.Rectangle -> ...
    is Shape.Triangle  -> ...
    // 'when' expression must be exhaustive — Pentagon not handled!
}
```

The compiler catches missing cases before the code ships.

---

# Companion Objects

Kotlin has no `static`. Use `companion object` instead.

```kotlin
class User private constructor(val id: Long, val name: String) {
    companion object {
        private var nextId = 1L

        fun create(name: String) = User(nextId++, name)
        fun anonymous()          = User(0L, "Anonymous")
    }
}

val alice = User.create("Alice")    // accessed via class name
val anon  = User.anonymous()
```

`private constructor` forces callers through the factory.

---

# `object` — Singleton

```kotlin
object AppConfig {
    val version  = "1.0.0"
    val debug    = false
    val maxRetries = 3
}

println(AppConfig.version)  // 1.0.0
```

Thread-safe lazy initialization. No class + companion needed — just `object`.

---

# `when` as an Expression

```kotlin
val grade = when (score) {
    in 90..100 -> "A"
    in 80..89  -> "B"
    in 70..79  -> "C"
    else       -> "F"
}
```

`when` without a subject:

```kotlin
val label = when {
    x < 0  -> "negative"
    x == 0 -> "zero"
    else   -> "positive"
}
```

---

# Key Takeaways

- `class Person(val name: String)` — constructor + properties in one line
- No `new` — `Person("Alice")` creates an instance
- `data class` → `equals`, `hashCode`, `toString`, `copy`, destructuring for free
- `copy(field = newValue)` — immutable update pattern
- `open` class/method to allow subclassing; `override` required
- `sealed class` → exhaustive `when`; compiler catches missing cases
- `companion object` → static-like factory methods
- `object Foo` → thread-safe singleton

---

# What's Next — Episode 5

**Collections & Functional Operations**

- `listOf`, `mutableListOf`, `mapOf`, `setOf`
- `filter`, `map`, `flatMap`, `reduce`, `fold`
- `groupBy`, `sortedBy`, `partition`
- Sequences — lazy evaluation for large collections

**The Debugger Diary** — Kotlin from Scratch
_"Understand the tools, not just the syntax."_
