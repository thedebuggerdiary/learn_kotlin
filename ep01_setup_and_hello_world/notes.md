# Episode 1 — Setup & Hello World

**Series:** Kotlin from Scratch
**Channel:** The Debugger Diary
**Prerequisites:** Basic programming experience in any language

---

## Episode Overview

This is the starting point for the Kotlin from Scratch series. By the end of this episode you will have Kotlin installed, a working Hello World program running from the command line, and an understanding of what makes Kotlin worth learning. We also tour the Kotlin REPL so you can experiment with the language interactively.

---

## Section 1: Why Kotlin?

Kotlin is a statically-typed language developed by JetBrains (the makers of IntelliJ IDEA). Google made it the preferred language for Android development in 2019. JetBrains uses it for their own server-side products. It runs on the JVM, compiles to JavaScript, and compiles to native binaries via Kotlin/Native.

**What Kotlin fixes compared to Java:**
- Null safety at the type system level — no more `NullPointerException` surprises
- Concise syntax — data classes, lambdas, extension functions, and string templates cut boilerplate dramatically
- Coroutines — first-class async support built into the standard library
- Interoperability — Kotlin and Java code can call each other freely in the same project

**What Kotlin is similar to:**
- Swift (for iOS) — similar null safety model, data types, and functional style
- Python — concise, readable, good for scripting
- Scala — functional features on the JVM, but Kotlin is much simpler

---

## Section 2: Install the JDK

Kotlin compiles to JVM bytecode, so you need a Java Development Kit installed first.

Download **JDK 17** (Long Term Support) or later from:
- **Adoptium** (Eclipse Temurin) — recommended for most users
- **Amazon Corretto** — AWS-tuned distribution, also free

Verify the install:

```bash
java -version
# openjdk version "17.0.9" 2023-10-17
# OpenJDK Runtime Environment Temurin-17.0.9+9 (build 17.0.9+9)
```

If `java -version` fails, the JDK binary directory is not on your PATH. Add it and restart your terminal.

---

## Section 3: Install Kotlin

### Option A — SDKMAN (Linux / macOS / WSL)

SDKMAN manages multiple JVM-ecosystem tool versions. If you don't have it:

```bash
curl -s "https://get.sdkman.io" | bash
source "$HOME/.sdkman/bin/sdkman-init.sh"
```

Install Kotlin:

```bash
sdk install kotlin
kotlinc -version
# kotlinc-jvm 2.1.0 (JRE 17.0.9)
```

### Option B — Homebrew (macOS)

```bash
brew install kotlin
kotlinc -version
```

### Option C — Manual install (Windows / any OS)

1. Go to the Kotlin GitHub releases page
2. Download the latest `kotlin-compiler-x.y.z.zip`
3. Extract it — you get a `kotlinc/` folder
4. Add `kotlinc/bin/` to your PATH environment variable
5. Open a new terminal: `kotlinc -version`

### Option D — IntelliJ IDEA (all platforms)

IntelliJ IDEA Community Edition bundles Kotlin — no separate compiler install needed. The IDE creates and manages a Kotlin SDK for you automatically when you create a Kotlin/JVM project.

---

## Section 4: The Kotlin REPL

Before writing files, try the REPL. Start it:

```bash
kotlinc
# Welcome to Kotlin version 2.1.0 (JRE 17.0.9)
# Type :help for help, :quit for quit
# >>>
```

Try these one by one:

```kotlin
>>> println("Hello, World!")
Hello, World!

>>> val name = "Debugger"
>>> println("Hello, $name!")
Hello, Debugger!

>>> 2 + 2
res2: kotlin.Int = 4

>>> (1..5).map { it * it }
res3: kotlin.collections.List<kotlin.Int> = [1, 4, 9, 16, 25]
```

Exit with `:quit`.

The REPL is great for trying syntax quickly. Everything we write in it also works in `.kt` files.

---

## Section 5: Hello World — Step by Step

### Create the file

Create `HelloWorld.kt`:

```kotlin
fun main() {
    println("Hello, World!")
}
```

That's the entire program. Compare this to Java's equivalent:

```java
public class HelloWorld {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
    }
}
```

Kotlin eliminates:
- `public class HelloWorld { }` wrapper — top-level functions are valid Kotlin
- `public static` — `fun main()` at the top level IS the entry point
- `String[] args` — the parameter is optional in Kotlin's `main`
- `System.out.println` — `println` is a global function in Kotlin's standard library

### Breaking it down

**`fun main()`**
`fun` is the keyword for declaring a function. `main` is the conventional entry point name — the JVM looks for a `main` method when starting your program. The parentheses are empty because we don't need to accept command-line arguments here (though you can add `args: Array<String>` if you need them).

**`println("Hello, World!")`**
`println` is a standard library function. It writes the string to standard output and appends a newline. There is no `System.out.` prefix — Kotlin imports common functions automatically.

**No semicolons**
Kotlin does not require semicolons at the end of statements. The compiler uses newlines as statement terminators. You can add semicolons, but the Kotlin style guide says not to.

### Compile and run

```bash
# Compile to a self-contained JAR
kotlinc HelloWorld.kt -include-runtime -jar hello.jar

# Run it
java -jar hello.jar
# Hello, World!
```

**`-include-runtime`** bundles the Kotlin standard library into the JAR so you can run it with `java` without putting the Kotlin runtime on the classpath separately. For production you would typically use Gradle or Maven to manage this, but for single-file experiments this flag is the simplest approach.

### Faster iteration with the script runner

For `.kts` (Kotlin Script) files, you can skip the compile step:

```bash
# Create HelloWorld.kts (no fun main needed)
echo 'println("Hello, World!")' > HelloWorld.kts

kotlinc -script HelloWorld.kts
# Hello, World!
```

`.kts` files are interpreted top-to-bottom like Python scripts. They are slower to start than compiled JARs but convenient for quick experiments. The rest of this series uses compiled `.kt` files.

---

## Section 6: String Templates

One of Kotlin's most-used convenience features is string templates. Instead of concatenating strings, embed expressions directly inside a string literal.

```kotlin
fun main() {
    val name = "Debugger Diary"
    val version = 2

    // Simple variable: $variableName
    println("Hello, $name!")

    // Expression: wrap in ${ }
    println("Kotlin version: ${version + 0}.x")
    println("Name length: ${name.length} characters")
    println("Uppercase: ${name.uppercase()}")
}
```

Output:
```
Hello, Debugger Diary!
Kotlin version: 2.x
Name length: 14 characters
Uppercase: DEBUGGER DIARY
```

**Rules:**
- `$name` — works for simple variable names
- `${expression}` — use braces for anything more complex (method calls, arithmetic, property access)

String templates are evaluated at runtime. They compile to `StringBuilder` append calls, so they are efficient.

---

## Section 7: Command-Line Arguments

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
kotlinc HelloArgs.kt -include-runtime -jar hello.jar
java -jar hello.jar Alice
# Hello, Alice!
```

---

## Section 8: IntelliJ IDEA Workflow

For longer programs the IDE is much faster than the command line. Here is the quickest path to running Kotlin in IntelliJ IDEA:

1. **File → New Project**
2. Select **Kotlin**, then **JVM | IDEA** (not Gradle yet — we add that in Episode 6)
3. Name the project `learn-kotlin-ep01`, choose a JDK
4. **Finish**
5. Right-click `src/` → **New → Kotlin File/Class** → name it `HelloWorld`
6. Type `main` and press Tab — IntelliJ expands it to a full `fun main()` template
7. Press **Ctrl+Shift+F10** (or the green run button in the gutter) to run

IntelliJ handles compilation behind the scenes. The Run panel at the bottom shows output.

**Kotlin REPL inside IntelliJ:**
Tools → Kotlin → Kotlin REPL — opens a live REPL connected to your project's classpath.

---

## Key Takeaways

- Kotlin runs on the JVM — install a JDK first, then the Kotlin compiler
- `fun main()` at the top level is the entry point — no class wrapper needed
- `println()` is a global function — no `System.out.` prefix
- Compile: `kotlinc File.kt -include-runtime -jar out.jar` → run: `java -jar out.jar`
- String templates: `"Hello, $name"` for simple vars, `"${expr}"` for expressions
- No semicolons — newlines terminate statements
- The REPL (`kotlinc` with no arguments) is great for quick experiments

---

## Common Errors

| Error | Cause | Fix |
|---|---|---|
| `kotlinc: command not found` | Kotlin not on PATH | Add `kotlinc/bin/` to PATH and restart terminal |
| `error: unresolved reference: main` | Typo or missing `fun main()` | Ensure the file has `fun main()` at top level |
| `java.io.IOException: Unable to open ...` | JAR not built | Run the `kotlinc ... -jar out.jar` step first |
| `java.lang.UnsupportedClassVersionError` | JAR built with a newer JDK than the one running it | Use the same JDK version to compile and run |
| Warning: `w: 'kotlinc-jvm' is experimental` | Using the REPL | Safe to ignore — the REPL is stable for learning |

---

## Further Reading

- kotlinlang.org/docs/getting-started — official getting started guide
- kotlinlang.org/docs/command-line — command-line compiler reference
- Kotlin Koans — interactive exercises at play.kotlinlang.org
- Episode 2: Variables, Types & Null Safety — `val`, `var`, nullable types, the Elvis operator
