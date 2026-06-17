# Episode 4 — Classes, Data Classes & Sealed Classes

**Series:** Kotlin from Scratch
**Channel:** The Debugger Diary
**Prerequisites:** Episode 3 (Functions & Lambdas)

---

## Episode Overview

Kotlin's class system is one of its most developer-friendly features. This episode covers regular classes with concise constructors, data classes that generate boilerplate automatically, companion objects for static-like members, sealed classes for exhaustive type hierarchies, and the `object` keyword for singletons. By the end you will understand when to reach for each of these tools.

---

## Section 1: Classes

A basic Kotlin class:

```kotlin
class Person {
    var name: String = ""
    var age: Int = 0
}
```

But Kotlin's primary constructor syntax is far more concise. Declare properties directly in the constructor:

```kotlin
class Person(val name: String, val age: Int)
```

That one line declares a class with two properties and a constructor that accepts both. Compare to Java:

```java
public class Person {
    private final String name;
    private final int age;
    public Person(String name, int age) {
        this.name = name;
        this.age = age;
    }
    public String getName() { return name; }
    public int getAge() { return age; }
}
```

### Creating instances

```kotlin
val alice = Person("Alice", 30)
println(alice.name)   // Alice
println(alice.age)    // 30
```

No `new` keyword in Kotlin.

### Adding behavior

```kotlin
class Person(val name: String, val age: Int) {
    fun greet() = "Hi, I'm $name and I'm $age years old."
    fun isAdult() = age >= 18
}

val alice = Person("Alice", 30)
println(alice.greet())    // Hi, I'm Alice and I'm 30 years old.
println(alice.isAdult())  // true
```

### The `init` block

If you need to run logic when an object is created, use `init`:

```kotlin
class Person(val name: String, val age: Int) {
    init {
        require(age >= 0) { "Age cannot be negative: $age" }
        require(name.isNotBlank()) { "Name cannot be blank" }
    }
}
```

`require` throws `IllegalArgumentException` if the condition is false — a clean way to validate constructor arguments.

---

## Section 2: Data Classes

A **data class** is designed for classes that primarily hold data. Adding the `data` modifier causes the compiler to generate four things automatically:

1. `equals()` — structural equality based on all constructor properties
2. `hashCode()` — consistent with `equals()`
3. `toString()` — readable representation
4. `copy()` — create a copy with some fields changed

```kotlin
data class Point(val x: Int, val y: Int)

val p1 = Point(3, 4)
val p2 = Point(3, 4)
val p3 = Point(5, 6)

println(p1)           // Point(x=3, y=4)
println(p1 == p2)     // true  — structural equality
println(p1 == p3)     // false
println(p1.hashCode() == p2.hashCode())  // true
```

### `copy()`

Create a new instance with some fields changed, leaving others intact:

```kotlin
val original = Point(3, 4)
val moved = original.copy(x = 10)
println(moved)  // Point(x=10, y=4)
```

This is the Kotlin equivalent of the immutable update pattern — instead of mutating an object, you create a new one with the changed values.

### Destructuring declarations

Data classes automatically support destructuring — unpacking the properties into individual variables:

```kotlin
val point = Point(3, 4)
val (x, y) = point
println("x=$x, y=$y")  // x=3, y=4

// Works great in for loops:
val points = listOf(Point(1, 2), Point(3, 4))
for ((x, y) in points) {
    println("($x, $y)")
}
```

Destructuring is based on `componentN()` functions that the compiler generates for each constructor property in order.

### What data classes are NOT for

- Classes that have complex identity (a database entity where two rows with the same fields are different records)
- Classes with a lot of mutable state
- Classes that should not be compared by value

For those cases, use a regular `class`.

---

## Section 3: Inheritance

```kotlin
open class Animal(val name: String) {
    open fun sound() = "..."
    fun breathe() = "$name breathes air."
}

class Dog(name: String) : Animal(name) {
    override fun sound() = "Woof"
}

class Cat(name: String) : Animal(name) {
    override fun sound() = "Meow"
}

val animals: List<Animal> = listOf(Dog("Rex"), Cat("Whiskers"), Dog("Buddy"))
for (animal in animals) {
    println("${animal.name}: ${animal.sound()}")
}
```

**Key differences from Java:**
- Classes are `final` by default — add `open` to allow subclassing
- Methods are `final` by default — add `open` to allow overriding
- `override` keyword is required — not optional like `@Override` in Java
- Call the superclass constructor in the `: Animal(name)` part of the class header

---

## Section 4: Sealed Classes

A **sealed class** is a restricted class hierarchy — the compiler knows all subclasses at compile time. This enables **exhaustive `when` expressions**: if you handle all subclasses, you don't need an `else` branch.

```kotlin
sealed class Shape {
    data class Circle(val radius: Double) : Shape()
    data class Rectangle(val width: Double, val height: Double) : Shape()
    data class Triangle(val base: Double, val height: Double) : Shape()
}

fun area(shape: Shape): Double = when (shape) {
    is Shape.Circle    -> Math.PI * shape.radius * shape.radius
    is Shape.Rectangle -> shape.width * shape.height
    is Shape.Triangle  -> 0.5 * shape.base * shape.height
    // No 'else' needed — compiler knows all subclasses
}

fun describe(shape: Shape): String = when (shape) {
    is Shape.Circle    -> "Circle with radius ${shape.radius}"
    is Shape.Rectangle -> "Rectangle ${shape.width}×${shape.height}"
    is Shape.Triangle  -> "Triangle base=${shape.base} height=${shape.height}"
}
```

```kotlin
val shapes = listOf(
    Shape.Circle(5.0),
    Shape.Rectangle(3.0, 4.0),
    Shape.Triangle(6.0, 8.0)
)

for (shape in shapes) {
    println("${describe(shape)} → area = ${"%.2f".format(area(shape))}")
}
```

Output:
```
Circle with radius 5.0 → area = 78.54
Rectangle 3.0×4.0 → area = 12.00
Triangle base=6.0 height=8.0 → area = 24.00
```

**Why sealed classes are powerful:**
If you add a new shape later (say `Shape.Pentagon`), every `when (shape)` expression without an `else` becomes a compile error until you handle the new case. This forces you to keep all your pattern-matching code up to date.

### Sealed interfaces (Kotlin 1.5+)

```kotlin
sealed interface Result<out T>
data class Success<T>(val value: T) : Result<T>
data class Failure(val error: String) : Result<Nothing>
object Loading : Result<Nothing>
```

This pattern (sometimes called a "sum type" or "discriminated union") is common for modeling operations that can succeed or fail.

---

## Section 5: Companion Objects

Kotlin does not have `static` members. Instead, use a **companion object** inside a class:

```kotlin
class User private constructor(val id: Long, val name: String) {
    companion object {
        private var nextId = 1L

        fun create(name: String): User {
            return User(nextId++, name)
        }

        fun anonymous(): User = User(0L, "Anonymous")
    }
}

val alice = User.create("Alice")
val anon  = User.anonymous()
println(alice)  // User(id=1, name=Alice) — if data class, otherwise User@...
println(anon.name)   // Anonymous
```

**`private constructor`** prevents direct instantiation — callers must use the factory methods in the companion object.

The companion object's members are accessed via the class name (`User.create`, `User.anonymous`), just like Java's static methods.

You can name the companion object:

```kotlin
companion object Factory {
    fun create(name: String): User = ...
}
// Still accessible as User.create() or User.Factory.create()
```

---

## Section 6: `object` — Singletons

The `object` keyword creates a class and its single instance simultaneously:

```kotlin
object AppConfig {
    val version = "1.0.0"
    val debug = false
    val maxRetries = 3

    fun connectionString(host: String, port: Int) = "$host:$port"
}

println(AppConfig.version)                        // 1.0.0
println(AppConfig.connectionString("db", 5432))   // db:5432
```

`object` declarations are thread-safe singletons — initialization happens lazily on first access.

**Object expressions** (anonymous objects):

```kotlin
val listener = object : Runnable {
    override fun run() {
        println("Running!")
    }
}
listener.run()
```

This is the Kotlin equivalent of Java's anonymous inner classes, but without the `new` keyword.

---

## Section 7: `when` Expression

Kotlin's `when` is both a statement and an expression, and it is far more powerful than Java's `switch`:

```kotlin
val x = 5

val description = when {
    x < 0  -> "negative"
    x == 0 -> "zero"
    x < 10 -> "small positive"
    else   -> "large positive"
}

println(description)  // small positive
```

`when` can also match on a value:

```kotlin
val grade = when (score) {
    in 90..100 -> "A"
    in 80..89  -> "B"
    in 70..79  -> "C"
    else       -> "F"
}
```

When used with a sealed class (as in Section 4), `when` is exhaustive and the `else` branch is not needed.

---

## Section 8: Putting It Together — Full Demo

```kotlin
sealed class Shape {
    data class Circle(val radius: Double) : Shape()
    data class Rectangle(val width: Double, val height: Double) : Shape()
    data class Triangle(val base: Double, val height: Double) : Shape()

    companion object {
        fun fromString(s: String): Shape? = when {
            s.startsWith("circle") -> {
                val r = s.removePrefix("circle:").toDoubleOrNull() ?: return null
                Circle(r)
            }
            s.startsWith("rect") -> {
                val parts = s.removePrefix("rect:").split("x")
                if (parts.size != 2) return null
                Rectangle(parts[0].toDouble(), parts[1].toDouble())
            }
            else -> null
        }
    }
}

fun Shape.area(): Double = when (this) {
    is Shape.Circle    -> Math.PI * radius * radius
    is Shape.Rectangle -> width * height
    is Shape.Triangle  -> 0.5 * base * height
}

fun main() {
    val shapes = listOf(
        Shape.Circle(5.0),
        Shape.Rectangle(3.0, 4.0),
        Shape.Triangle(6.0, 8.0)
    )

    shapes.forEach { shape ->
        println("$shape → area = ${"%.2f".format(shape.area())}")
    }

    // copy() demo
    val original = Shape.Circle(5.0)
    val bigger = original.copy(radius = 10.0)
    println("Original: $original")
    println("Bigger: $bigger")

    // destructuring demo
    val (w, h) = Shape.Rectangle(3.0, 4.0)
    println("Width=$w, Height=$h")

    // factory from companion
    val parsed = Shape.fromString("circle:7.5")
    println("Parsed: $parsed")
}
```

---

## Key Takeaways

- `class Person(val name: String)` — primary constructor declares properties in one line
- No `new` keyword — `Person("Alice")` creates an instance
- `data class` generates `equals`, `hashCode`, `toString`, `copy`, and destructuring
- `copy()` for immutable updates: `original.copy(field = newValue)`
- `open` on class and method to allow subclassing/overriding; `override` is required
- `sealed class` — compiler knows all subclasses; enables exhaustive `when`
- `companion object` — static-like members accessed via the class name
- `object Foo { }` — a thread-safe singleton
- `when` is an expression — can be assigned to a variable

---

## Common Errors

| Error | Cause | Fix |
|---|---|---|
| `This type is final, so it cannot be inherited from` | Subclassing a non-open class | Add `open` to the base class |
| `'override' is only allowed on member declarations` | Typo or wrong placement of `override` | Add `open` to the base method and correct `override` placement |
| `'when' expression must be exhaustive` | Missing branch in sealed class `when` | Add the missing case or an `else` branch |
| `Unresolved reference: copy` | Calling `copy()` on a non-data class | Add `data` modifier, or write `copy()` manually |

---

## Further Reading

- kotlinlang.org/docs/classes — Kotlin classes and inheritance
- kotlinlang.org/docs/data-classes — data classes
- kotlinlang.org/docs/sealed-classes — sealed classes and interfaces
- kotlinlang.org/docs/object-declarations — object, companion object
- Episode 5: Collections & Functional Operations
