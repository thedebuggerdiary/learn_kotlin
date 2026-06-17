# Kotlin from Scratch
**Channel:** The Debugger Diary

## Series Goal

This series teaches Kotlin from the ground up, targeting developers who already know at least one language (Python, Java, C++, or similar) and want to become productive in Kotlin quickly. You will learn the language core — types, functions, classes, collections, and coroutines — and finish with a working introduction to both Android and server-side Kotlin (Ktor). Each episode is standalone; you can watch them in order or jump to the topic you need.

---

## Episode Plan

| # | Title | Key Topics | Demo | Duration Est. |
|---|-------|-----------|------|--------------|
| 1 | Setup & Hello World | Install Kotlin, SDKMAN, IntelliJ IDEA, `fun main`, `println`, string templates, running with `kotlinc` | Hello World CLI program | 12–15 min |
| 2 | Variables, Types & Null Safety | `val` vs `var`, type inference, Int/String/Boolean/Double, nullable types `?`, safe call `?.`, Elvis `?:`, `!!`, `let` | Nullable user profile reader | 15–18 min |
| 3 | Functions & Lambdas | `fun`, default params, named args, single-expression functions, higher-order functions, lambdas, `it`, extension functions | Custom filter/transform pipeline | 15–18 min |
| 4 | Classes, Data Classes & Sealed Classes | `class`, primary constructor, properties, `data class`, `copy`, destructuring, `companion object`, `sealed class`, `object` singleton | Shape hierarchy with sealed classes | 18–22 min |
| 5 | Collections & Functional Operations | `listOf`/`mutableListOf`, `mapOf`, `setOf`, `filter`, `map`, `flatMap`, `reduce`, `fold`, `groupBy`, `sortedBy`, Sequences | Employee dataset query pipeline | 15–18 min |
| 6 | Coroutines — Async Made Easy | Why coroutines, `suspend`, `CoroutineScope`, `launch`, `async`/`await`, `Dispatchers`, structured concurrency, error handling | Concurrent API fetcher (simulated) | 18–22 min |
| 7 | Kotlin for Android & Ktor | Android: Activity, ViewModel, StateFlow; Ktor: routing, request/response, JSON; choosing the right target | Hello World server (Ktor) + Android snippet | 15–18 min |

**Total series:** ~108–131 minutes across 7 episodes

---

## Prerequisites

### Knowledge
- Basic programming experience in any language (Python, Java, JavaScript, C++)
- Understanding of what a function, variable, and class is
- For Episode 6: familiarity with the concept of async/threading helps but is not required
- For Episode 7: basic Android Studio experience (Android track) or HTTP concepts (Ktor track)

### Tools to Install

**JDK 17+**
- Download from Adoptium (Eclipse Temurin) or Amazon Corretto
- Verify: `java -version`

**Kotlin compiler**
- Via SDKMAN (Linux/macOS): `sdk install kotlin`
- Via Homebrew: `brew install kotlin`
- Windows: download from the Kotlin GitHub releases page, add `bin/` to PATH
- Bundled in IntelliJ IDEA — no separate install needed if using the IDE
- Verify: `kotlinc -version`

**IntelliJ IDEA (recommended)**
- Community Edition is free and fully supports Kotlin
- Download from jetbrains.com/idea
- File → New Project → Kotlin → JVM

**Gradle** (Episodes 6–7)
- Bundled with IntelliJ project scaffolding; no separate install needed
- Or via SDKMAN: `sdk install gradle`

**Marp** (for slides)
- VS Code extension: "Marp for VS Code"
- Or CLI: `npm install -g @marp-team/marp-cli`

---

## Repository Structure

```
learn_kotlin/
├── VIDEO_SERIES_PLAN.md       ← You are here
├── README.md
├── ep01_setup_and_hello_world/
│   ├── slides.md              ← Marp presentation
│   ├── notes.md               ← Full reference + source code
│   └── code/
│       └── HelloWorld.kt
├── ep02_variables_types_null_safety/
│   ├── slides.md
│   ├── notes.md
│   └── code/
│       └── NullSafety.kt
├── ep03_functions_and_lambdas/
│   ├── slides.md
│   ├── notes.md
│   └── code/
│       └── Functions.kt
├── ep04_classes_data_classes/
│   ├── slides.md
│   ├── notes.md
│   └── code/
│       └── Shapes.kt
├── ep05_collections_functional/
│   ├── slides.md
│   ├── notes.md
│   └── code/
│       └── Employees.kt
├── ep06_coroutines/
│   ├── slides.md
│   ├── notes.md
│   └── code/
│       ├── build.gradle.kts
│       └── Fetcher.kt
└── ep07_android_and_ktor/
    ├── slides.md
    ├── notes.md
    └── code/
        ├── KtorServer.kt
        └── build.gradle.kts
```

---

## How to Use This Repo

- **Slides** (`slides.md`): Open in VS Code with the Marp extension for a live preview. Export to PDF or HTML for recording.
- **Notes** (`notes.md`): Full script/reference. Read before recording. Contains all source code, explanations, and talking points.
- **Code** (`code/`): Runnable Kotlin files for each episode. Compile and run with `kotlinc <file>.kt -include-runtime -jar out.jar && java -jar out.jar`, or open the folder in IntelliJ IDEA.
