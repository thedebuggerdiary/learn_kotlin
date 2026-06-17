---
marp: true
theme: default
paginate: true
backgroundColor: #ffffff
---

# Setup & Hello World
### Episode 1 — Kotlin from Scratch
**The Debugger Diary**

---

# Why Kotlin?

- Developed by **JetBrains** — runs on JVM, JS, and Native
- **Preferred language for Android** since 2019 (Google)
- Fixes Java's biggest pain points:
  - **Null safety** baked into the type system
  - **Concise syntax** — data classes, lambdas, string templates
  - **Coroutines** — async that feels like sync
- 100% interoperable with Java

---

# What Kotlin Replaces

```java
// Java — Hello World
public class HelloWorld {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
    }
}
```

```kotlin
// Kotlin — Hello World
fun main() {
    println("Hello, World!")
}
```

No class wrapper. No `static`. No `System.out.`. No semicolons.

---

# Step 0: Install the JDK

Kotlin compiles to JVM bytecode — JDK comes first.

```bash
# Download JDK 17+ from Adoptium or Amazon Corretto
java -version
# openjdk version "17.0.9"
```

---

# Step 1: Install Kotlin

**SDKMAN (Linux / macOS / WSL)**
```bash
sdk install kotlin
kotlinc -version
# kotlinc-jvm 2.1.0 (JRE 17.0.9)
```

**Homebrew (macOS)**
```bash
brew install kotlin
```

**Windows** — download from the Kotlin GitHub releases page, add `bin/` to PATH

**IntelliJ IDEA** — Kotlin is bundled, no separate install needed

---

# The Kotlin REPL

```bash
kotlinc
# Welcome to Kotlin version 2.1.0
# >>>
```

```kotlin
>>> println("Hello, World!")
Hello, World!

>>> val name = "Debugger"
>>> println("Hello, $name!")
Hello, Debugger!

>>> (1..5).map { it * it }
res3: kotlin.collections.List<kotlin.Int> = [1, 4, 9, 16, 25]
```

Type `:quit` to exit.

---

# Hello World

```kotlin
fun main() {
    println("Hello, World!")
}
```

| Piece | What it does |
|---|---|
| `fun` | Declares a function |
| `main` | Entry point — the JVM looks for this |
| `println` | Global stdlib function — writes + newline |
| No semicolons | Kotlin doesn't need them |

---

# Compile & Run

```bash
# Step 1 — compile
kotlinc HelloWorld.kt -include-runtime -jar hello.jar

# Step 2 — run
java -jar hello.jar
# Hello, World!
```

`-include-runtime` bundles the Kotlin stdlib so the JAR is self-contained.

**Quick script mode** (no compile step):
```bash
# HelloWorld.kts
println("Hello, World!")

kotlinc -script HelloWorld.kts
```

---

# String Templates

```kotlin
fun main() {
    val name = "Debugger Diary"

    // $variable — simple substitution
    println("Hello, $name!")

    // ${expression} — for method calls, arithmetic, etc.
    println("Length: ${name.length}")
    println("Upper: ${name.uppercase()}")
}
```

Output:
```
Hello, Debugger Diary!
Length: 14
Upper: DEBUGGER DIARY
```

No string concatenation needed.

---

# Command-Line Arguments

```kotlin
fun main(args: Array<String>) {
    if (args.isEmpty()) {
        println("Usage: hello <name>")
        return
    }
    println("Hello, ${args[0]}!")
}
```

```bash
java -jar hello.jar Alice
# Hello, Alice!
```

---

# IntelliJ IDEA Workflow

1. **File → New Project → Kotlin → JVM | IDEA**
2. Pick a JDK, name the project
3. Right-click `src/` → **New → Kotlin File/Class**
4. Type `main` + Tab → full `fun main()` template appears
5. **Ctrl+Shift+F10** to run

No terminal needed. Output appears in the Run panel.

---

# Key Takeaways

- JDK first, then Kotlin compiler
- `fun main()` at top level — no class wrapper
- `println()` — no `System.out.` prefix needed
- Compile → `kotlinc File.kt -include-runtime -jar out.jar`
- Run → `java -jar out.jar`
- String templates → `"Hello, $name"` and `"${expr}"`
- REPL → `kotlinc` with no arguments

---

# What's Next — Episode 2

**Variables, Types & Null Safety**

- `val` vs `var` — immutable vs mutable
- Type inference — Kotlin figures it out
- Nullable types `String?` — how Kotlin prevents NullPointerException
- Safe call `?.` and Elvis `?:` operators
- `!!` — when you're sure it's not null
- `let` — run a block only when not null

**The Debugger Diary** — Kotlin from Scratch
_"Understand the tools, not just the syntax."_
