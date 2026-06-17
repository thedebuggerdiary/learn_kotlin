# Kotlin from Scratch

A YouTube video series by **The Debugger Diary** that teaches Kotlin from the ground up, targeting developers who already know at least one language and want to learn Kotlin quickly.

You will learn variables and null safety, functions and lambdas, classes and data classes, collections, coroutines, and finish with a working introduction to Android and Ktor.

---

## Who This Is For

- Python, Java, or C++ developers who want to add Kotlin to their toolkit
- Android developers coming from Java who want to write idiomatic Kotlin
- Backend developers curious about Kotlin as an alternative to Java/Go/Python
- Anyone who wants to understand what makes Kotlin's null safety and coroutines special

No prior Kotlin knowledge needed. Basic programming experience in any language is enough to follow from Episode 1.

---

## Episodes

| # | Folder | Title |
|---|--------|-------|
| 1 | [ep01_setup_and_hello_world](ep01_setup_and_hello_world/) | Setup & Hello World |
| 2 | [ep02_variables_types_null_safety](ep02_variables_types_null_safety/) | Variables, Types & Null Safety |
| 3 | [ep03_functions_and_lambdas](ep03_functions_and_lambdas/) | Functions & Lambdas |
| 4 | [ep04_classes_data_classes](ep04_classes_data_classes/) | Classes, Data Classes & Sealed Classes |
| 5 | [ep05_collections_functional](ep05_collections_functional/) | Collections & Functional Operations |
| 6 | [ep06_coroutines](ep06_coroutines/) | Coroutines — Async Made Easy |
| 7 | [ep07_android_and_ktor](ep07_android_and_ktor/) | Kotlin for Android & Ktor |

---

## How to Use This Repo

Each episode folder contains:

- **`slides.md`** — Marp Markdown presentation. Open in VS Code with the [Marp for VS Code](https://marketplace.visualstudio.com/items?itemName=marp-team.marp-vscode) extension for a live slide preview. Export to PDF/HTML for screen recording.
- **`notes.md`** — Complete reference document with full explanations, all source code, talking points, and further reading.
- **`code/`** — Runnable Kotlin source files for the episode.

---

## Setup

### Install the JDK

Download JDK 17 or later from [Adoptium](https://adoptium.net) or [Amazon Corretto](https://aws.amazon.com/corretto/). Verify:

```bash
java -version
# openjdk version "17.x.x" ...
```

### Install Kotlin

**Via SDKMAN (Linux/macOS):**
```bash
sdk install kotlin
kotlinc -version
# kotlinc-jvm 2.x.x (JRE ...)
```

**Via Homebrew (macOS):**
```bash
brew install kotlin
```

**Windows:** Download the compiler from the [Kotlin GitHub releases page](https://github.com/JetBrains/kotlin/releases). Add the `bin/` folder to your PATH.

**IntelliJ IDEA:** Kotlin is bundled — no separate install needed.

### Run a Kotlin file

```bash
# Compile to a self-contained JAR
kotlinc HelloWorld.kt -include-runtime -jar hello.jar

# Run it
java -jar hello.jar
```

Or use the Kotlin REPL for quick experiments:

```bash
kotlinc
# Welcome to Kotlin version 2.x.x
# >>>
```

### Marp (for slides)

Install the **Marp for VS Code** extension, or use the CLI:

```bash
npm install -g @marp-team/marp-cli
marp ep01_setup_and_hello_world/slides.md --pdf
```

---

## See Also

- `VIDEO_SERIES_PLAN.md` — full episode breakdown with topics, demos, and duration estimates
