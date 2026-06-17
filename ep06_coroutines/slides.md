---
marp: true
theme: default
paginate: true
backgroundColor: #ffffff
---

# Coroutines — Async Made Easy
### Episode 6 — Kotlin from Scratch
**The Debugger Diary**

---

# The Problem

**Threads** are expensive (~1MB stack each). 10,000 concurrent tasks = ~10GB of RAM.

**Callbacks** solve memory, but create pyramid hell:

```javascript
fetchUser(id, function(user) {
    fetchOrders(user.id, function(orders) {
        fetchProduct(orders[0].id, function(product) {
            // ...deeper and deeper
        });
    });
});
```

**Coroutines:** suspend without blocking a thread; resume when ready.

---

# Coroutines — The Solution

```kotlin
suspend fun fetchUser(id: Int): User {
    delay(300)           // suspend — thread is FREE during the wait
    return User(id, "Alice")
}
```

```kotlin
fun main() = runBlocking {
    val user = fetchUser(1)  // reads like sync code
    println(user.name)       // Alice
}
```

10,000 suspended coroutines ≈ a few MB of memory.
10,000 threads ≈ ~10 GB.

---

# Add the Dependency

```kotlin
// build.gradle.kts
dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")
}
```

---

# Your First Coroutine

```kotlin
fun main() = runBlocking {
    launch {
        delay(1000)
        println("Coroutine 1 done")
    }
    launch {
        delay(500)
        println("Coroutine 2 done")
    }
    println("Both launched")
}
```

```
Both launched
Coroutine 2 done    ← after 500ms
Coroutine 1 done    ← after 1000ms
```

Two coroutines, one thread, concurrent execution.

---

# Builders

| Builder | Returns | Use for |
|---|---|---|
| `runBlocking { }` | `T` | `main()` and tests — bridges to coroutines |
| `launch { }` | `Job` | Fire and forget |
| `async { }` | `Deferred<T>` | Concurrent operation with a result |

```kotlin
val job      = launch { doWork() }
val deferred = async  { computeValue() }
val result   = deferred.await()   // suspend until ready
```

---

# `async` / `await` — Concurrent Results

```kotlin
// Sequential — 300 + 200 = 500ms
val user  = fetchUser(1)
val score = fetchScore(user)

// Concurrent — max(300, 200) = 300ms
val userD  = async { fetchUser(1)   }
val scoreD = async { fetchScore("X") }
val user   = userD.await()
val score  = scoreD.await()
```

`await()` suspends until the `Deferred` has a value.

---

# `suspend` Functions

```kotlin
suspend fun fetchData(id: Int): String {
    delay(200)
    return "Data for $id"
}
```

- Can only be called from another `suspend` function or a coroutine
- Enforced at **compile time**
- `delay`, `withContext`, `await` are all suspend functions

---

# Dispatchers — Which Thread?

| Dispatcher | Use for |
|---|---|
| `Dispatchers.Default` | CPU-intensive (algorithms, JSON parsing) |
| `Dispatchers.IO` | File, network, database |
| `Dispatchers.Main` | Android UI thread |

```kotlin
suspend fun readFile(path: String): String =
    withContext(Dispatchers.IO) {
        File(path).readText()   // runs on IO thread pool
    }
```

`withContext` switches dispatcher without launching a new coroutine.

---

# Structured Concurrency

A scope does not complete until all its children complete (or fail).

```kotlin
suspend fun processAll(): String = coroutineScope {
    val a = async { compute("A") }
    val b = async { compute("B") }
    val c = async { compute("C") }
    "${a.await()} ${b.await()} ${c.await()}"
    // coroutineScope waits here for all three
}
```

If any child throws, remaining children are cancelled.
No orphaned coroutines running in the background.

---

# Cancellation

```kotlin
val job = launch {
    repeat(1000) { i ->
        println("Processing $i")
        delay(100)              // ← cancellation checked here
    }
}

delay(500)
job.cancel()
job.join()
println("Cancelled.")
```

Cancellation is **cooperative** — checked at every suspend point.
For CPU loops: `if (!isActive) break` or `yield()` periodically.

---

# Error Handling

```kotlin
// In launch — try/catch inside the coroutine
launch {
    try {
        riskyOperation()
    } catch (e: Exception) {
        println("Caught: ${e.message}")
    }
}

// In async — exception rethrown on await()
val deferred = async { riskyOperation() }
try {
    deferred.await()
} catch (e: Exception) {
    println("Caught: ${e.message}")
}
```

---

# Putting It Together

```kotlin
suspend fun buildDashboard(userId: Int): Dashboard = coroutineScope {
    val profile = async { fetchProfile(userId) }  // 300ms
    val posts   = async { fetchPosts(userId) }    // 200ms
    Dashboard(profile.await(), posts.await())
    // total: 300ms, not 500ms
}

fun main() = runBlocking {
    val dashboards = (1..5).map { async { buildDashboard(it) } }.awaitAll()
    // All 5 users fetched concurrently — ~300ms total
    dashboards.forEach { println("${it.profile.name}: ${it.posts.count} posts") }
}
```

---

# Key Takeaways

- Coroutines **suspend** without blocking — thread stays free
- `runBlocking` for `main()` / tests; `launch` for fire-and-forget; `async` for results
- `suspend fun` — compiler-enforced; only callable from coroutine context
- `withContext(Dispatcher)` — switch thread pool, same coroutine
- `coroutineScope { }` — structured scope, waits for all children
- Cancellation is cooperative — suspend points are check points
- `async { }.await()` — concurrent operations with clean sequential-style code

---

# What's Next — Episode 7

**Kotlin for Android & Ktor**

- Android: Activity lifecycle, ViewModel, StateFlow
- Ktor: routing, request/response, JSON serialization
- Gradle project structure
- Choosing between Android and backend Kotlin

**The Debugger Diary** — Kotlin from Scratch
_"Understand the tools, not just the syntax."_
