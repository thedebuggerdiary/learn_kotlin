# Episode 6 — Coroutines — Async Made Easy

**Series:** Kotlin from Scratch
**Channel:** The Debugger Diary
**Prerequisites:** Episode 5 (Collections & Functional Operations)

---

## Episode Overview

Coroutines are Kotlin's answer to asynchronous programming. They let you write non-blocking code that reads like sequential, synchronous code — no callback pyramids, no `.then()` chains, no manual thread management. This episode covers `suspend` functions, `launch`, `async`/`await`, `CoroutineScope`, `Dispatchers`, structured concurrency, and error handling. By the end you will understand how to run multiple async operations concurrently with simple, readable code.

---

## Section 1: The Problem Coroutines Solve

### The thread-per-task problem

Traditional multithreading: one thread per concurrent task.

```kotlin
// One thread per network call — does not scale
Thread {
    val result = fetchFromNetwork()  // blocks this thread for 500ms
    println(result)
}.start()
```

Threads are expensive. A JVM thread typically consumes ~1MB of stack space. If your server handles 10,000 concurrent requests, that's ~10GB of memory just for thread stacks.

### The callback problem

Non-blocking I/O callbacks avoid thread overhead but create deeply nested "callback hell":

```javascript
// JavaScript callback pyramid (the problem Kotlin avoids)
fetchUser(id, function(user) {
    fetchOrders(user.id, function(orders) {
        fetchProduct(orders[0].productId, function(product) {
            // Three levels deep and counting...
        });
    });
});
```

### Coroutines: suspend and resume

A coroutine is a computation that can **suspend** — pause its execution without blocking a thread — and **resume** later. While suspended, the thread is free to run other coroutines.

```kotlin
suspend fun fetchUser(id: String): User {
    delay(500)  // suspend for 500ms — thread is free during this wait
    return User(id, "Alice")
}

// At the call site, it looks synchronous:
val user = fetchUser("123")
println(user.name)  // Alice
```

10,000 suspended coroutines take a fraction of the memory of 10,000 threads.

---

## Section 2: Add the Dependency

Coroutines are a separate library. Add to your `build.gradle.kts`:

```kotlin
dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")
}
```

For Android, use `kotlinx-coroutines-android` instead (includes the `Main` dispatcher for the UI thread).

---

## Section 3: Your First Coroutine

```kotlin
import kotlinx.coroutines.*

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

// Output:
// Both launched
// Coroutine 2 done   (after 500ms)
// Coroutine 1 done   (after 1000ms)
```

### What each piece does

**`runBlocking { }`**
Bridges the regular world and the coroutine world. Blocks the calling thread until all coroutines inside finish. Use this in `main()` and tests — not in production async code.

**`launch { }`**
Starts a new coroutine that runs concurrently. Returns a `Job` (a handle to the running coroutine). The result of `launch` is discarded — use it for "fire and forget" tasks.

**`delay(ms)`**
A suspending function. Suspends the coroutine for the given duration without blocking the thread. This is the coroutine equivalent of `Thread.sleep()`.

---

## Section 4: `suspend` Functions

Any function that calls a suspend function must itself be a `suspend` function (or run inside a coroutine builder like `launch` or `runBlocking`).

```kotlin
suspend fun fetchData(id: Int): String {
    delay(200)  // simulates a network call
    return "Data for item $id"
}

fun main() = runBlocking {
    val result = fetchData(42)  // suspend function — called from coroutine context
    println(result)             // Data for item 42
}
```

The `suspend` modifier tells the compiler: "this function may pause execution." You cannot call `suspend` functions from regular (non-suspend) code. This is enforced at compile time.

---

## Section 5: `async` and `await` — Concurrent Results

`launch` is fire-and-forget. When you need the **result** of a concurrent operation, use `async` and `await`:

```kotlin
import kotlinx.coroutines.*

suspend fun fetchUser(id: Int): String {
    delay(300)
    return "User$id"
}

suspend fun fetchScore(userId: String): Int {
    delay(200)
    return (userId.hashCode() % 100).let { if (it < 0) -it else it }
}

fun main() = runBlocking {
    // Sequential — total time: 300 + 200 = 500ms
    val user = fetchUser(1)
    val score = fetchScore(user)
    println("Sequential: $user score=$score")

    // Concurrent — total time: max(300, 200) = 300ms
    val userDeferred = async { fetchUser(2) }
    val scoreDeferred = async { fetchScore("User2") }
    val user2 = userDeferred.await()
    val score2 = scoreDeferred.await()
    println("Concurrent: $user2 score=$score2")
}
```

`async { }` returns a `Deferred<T>` — a future result. `await()` suspends until the value is ready.

### `async` shorthand with `awaitAll`

```kotlin
val results = (1..5).map { id ->
    async { fetchUser(id) }
}.awaitAll()

println(results)  // all 5 users fetched concurrently
```

---

## Section 6: CoroutineScope and Dispatchers

Every coroutine runs within a **scope** and on a **dispatcher**.

### CoroutineScope

A scope tracks all coroutines launched within it. When a scope is cancelled, all its children are cancelled automatically. This is the basis of **structured concurrency**.

```kotlin
coroutineScope {
    launch { /* child coroutine 1 */ }
    launch { /* child coroutine 2 */ }
    // coroutineScope suspends until all children complete
}
// execution reaches here only when both children are done (or one fails)
```

`coroutineScope` is a suspend function — it creates a new scope and waits for all children.

### Dispatchers

A dispatcher decides which thread (or thread pool) runs a coroutine.

| Dispatcher | Use for |
|---|---|
| `Dispatchers.Default` | CPU-intensive work (computations, algorithms) |
| `Dispatchers.IO` | I/O operations (file, network, database) |
| `Dispatchers.Main` | Android/UI thread operations |
| `Dispatchers.Unconfined` | Testing; rarely used in production |

Switch dispatchers with `withContext`:

```kotlin
suspend fun readFile(path: String): String = withContext(Dispatchers.IO) {
    // This block runs on an IO thread
    java.io.File(path).readText()
}

suspend fun processData(data: String): List<String> = withContext(Dispatchers.Default) {
    // CPU work on the default thread pool
    data.split("\n").filter { it.isNotBlank() }
}
```

`withContext` suspends the current coroutine, switches to the given dispatcher, runs the block, then switches back. It does not start a new coroutine — it changes the execution context.

---

## Section 7: Structured Concurrency

Structured concurrency is the principle that coroutines are always launched within a scope, and the scope is responsible for managing their lifetime.

**The guarantee:** A parent scope does not complete until all its children complete (or fail).

```kotlin
suspend fun processAll(): String = coroutineScope {
    val a = async { heavyComputation("A") }
    val b = async { heavyComputation("B") }
    val c = async { heavyComputation("C") }
    // All three run concurrently. coroutineScope waits for all.
    "${a.await()} ${b.await()} ${c.await()}"
}
```

If any child fails, the exception propagates to the scope, which cancels the remaining children. You never have orphaned coroutines running in the background.

---

## Section 8: Cancellation

Coroutines support cooperative cancellation. A coroutine checks for cancellation at every suspension point.

```kotlin
fun main() = runBlocking {
    val job = launch {
        repeat(1000) { i ->
            println("Processing $i...")
            delay(100)  // suspension point — cancellation is checked here
        }
    }

    delay(500)
    println("Cancelling...")
    job.cancel()   // cancel the coroutine
    job.join()     // wait for it to finish cleanup
    println("Cancelled.")
}

// Output:
// Processing 0...
// Processing 1...
// Processing 2...
// Processing 3...
// Processing 4...
// Cancelling...
// Cancelled.
```

### Making CPU-bound code cancellable

CPU-bound loops don't have natural suspension points. Use `isActive` to check:

```kotlin
launch {
    var i = 0
    while (isActive) {  // check for cancellation
        process(i++)
    }
}
```

Or use `yield()` to give the coroutine runtime a chance to cancel:

```kotlin
launch {
    for (i in 1..1_000_000) {
        if (i % 1000 == 0) yield()  // suspension point every 1000 iterations
        compute(i)
    }
}
```

---

## Section 9: Error Handling

### try/catch in coroutines

```kotlin
fun main() = runBlocking {
    val job = launch {
        try {
            delay(100)
            throw RuntimeException("Something went wrong")
        } catch (e: Exception) {
            println("Caught in coroutine: ${e.message}")
        }
    }
    job.join()
}
// Caught in coroutine: Something went wrong
```

### `async` exception handling

Exceptions in `async` are stored in the `Deferred` and rethrown when you call `await()`:

```kotlin
val deferred = async {
    delay(100)
    throw RuntimeException("Async failure")
}

try {
    deferred.await()
} catch (e: RuntimeException) {
    println("Caught: ${e.message}")  // Caught: Async failure
}
```

### `CoroutineExceptionHandler`

For unhandled exceptions in `launch`, use a `CoroutineExceptionHandler`:

```kotlin
val handler = CoroutineExceptionHandler { _, exception ->
    println("Unhandled: ${exception.message}")
}

val scope = CoroutineScope(Dispatchers.Default + handler)
scope.launch {
    throw RuntimeException("Boom")
}
// Unhandled: Boom
```

---

## Section 10: Putting It Together — Concurrent Fetcher

```kotlin
import kotlinx.coroutines.*

data class UserProfile(val id: Int, val name: String)
data class UserPosts(val userId: Int, val count: Int)
data class Dashboard(val profile: UserProfile, val posts: UserPosts)

suspend fun fetchProfile(id: Int): UserProfile {
    delay(300)  // simulate network
    return UserProfile(id, "User$id")
}

suspend fun fetchPosts(userId: Int): UserPosts {
    delay(200)  // simulate network
    return UserPosts(userId, (userId * 7) % 50)
}

suspend fun buildDashboard(userId: Int): Dashboard = coroutineScope {
    val profile = async { fetchProfile(userId) }
    val posts   = async { fetchPosts(userId) }
    Dashboard(profile.await(), posts.await())
    // Total time: max(300, 200) = 300ms, not 300+200=500ms
}

fun main() = runBlocking {
    println("Loading dashboards...")
    val start = System.currentTimeMillis()

    val dashboards = (1..5).map { userId ->
        async { buildDashboard(userId) }
    }.awaitAll()

    val elapsed = System.currentTimeMillis() - start
    println("Loaded ${dashboards.size} dashboards in ${elapsed}ms")
    dashboards.forEach { d ->
        println("  ${d.profile.name} — ${d.posts.count} posts")
    }
}
```

With sequential fetching this would take 5 × (300+200) = 2500ms. With coroutines it takes ~300ms.

---

## Key Takeaways

- A coroutine **suspends** (pauses without blocking a thread) at `delay`, `await`, `withContext`, and other suspend points
- `runBlocking { }` — bridges the regular world to coroutines (main / tests only)
- `launch { }` — fire and forget; returns a `Job`
- `async { }` — returns a `Deferred<T>`; call `.await()` to get the result
- `suspend fun` — can only be called from another suspend function or a coroutine
- `coroutineScope { }` — structured scope; waits for all children
- `withContext(Dispatcher)` — switch dispatcher without starting a new coroutine
- Cancellation is cooperative — checked at every suspend point
- Structured concurrency: parent scope owns children; cancellation propagates

---

## Common Errors

| Error | Cause | Fix |
|---|---|---|
| `Suspend function 'xxx' should be called only from a coroutine or another suspend function` | Calling suspend from non-suspend context | Wrap in `runBlocking { }` (main/test) or mark caller as `suspend` |
| `BlockingCall` lint warning (Android) | Using `runBlocking` on the main thread | Use `lifecycleScope.launch` or `viewModelScope.launch` instead |
| `CancellationException` not caught | Cancellation propagates as an exception | Do not catch `CancellationException` unless re-throwing it |
| Coroutine keeps running after cancel | CPU-bound code without suspension points | Add `yield()` or check `isActive` in tight loops |

---

## Further Reading

- kotlinlang.org/docs/coroutines-overview — official coroutines guide
- kotlinlang.org/docs/coroutines-guide — hands-on coroutines guide (detailed)
- github.com/Kotlin/kotlinx.coroutines — source and examples
- Episode 7: Kotlin for Android & Ktor
