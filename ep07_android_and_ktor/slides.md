---
marp: true
theme: default
paginate: true
backgroundColor: #ffffff
---

# Kotlin for Android & Ktor
### Episode 7 — Kotlin from Scratch
**The Debugger Diary**

---

# Two Tracks

```
                    Kotlin
                      │
           ┌──────────┴──────────┐
           │                     │
        Android               Ktor (Backend)
           │                     │
    Mobile apps            REST APIs
    Jetpack Compose        HTTP server
    ViewModel + StateFlow  Coroutine-native
    Google Play Store      Any JVM host
```

Both use: Gradle, coroutines, data classes, sealed classes, null safety.

---

# Ktor — Hello World Server

```kotlin
fun main() {
    embeddedServer(Netty, port = 8080) {
        routing {
            get("/") {
                call.respondText("Hello from Ktor!")
            }
        }
    }.start(wait = true)
}
```

```bash
./gradlew run
curl http://localhost:8080/
# Hello from Ktor!
```

Every route handler is a **suspend lambda** — coroutines are the default.

---

# Ktor — JSON REST API

```kotlin
@Serializable
data class User(val id: Int, val name: String, val email: String)

embeddedServer(Netty, port = 8080) {
    install(ContentNegotiation) { json() }

    routing {
        get("/users")     { call.respond(users) }
        get("/users/{id}") {
            val id   = call.parameters["id"]?.toIntOrNull()
                ?: return@get call.respond(HttpStatusCode.BadRequest)
            val user = users.find { it.id == id }
                ?: return@get call.respond(HttpStatusCode.NotFound)
            call.respond(user)
        }
        post("/users") {
            val req  = call.receive<CreateUserRequest>()
            val user = User(nextId++, req.name, req.email)
            users.add(user)
            call.respond(HttpStatusCode.Created, user)
        }
    }
}
```

---

# `@Serializable` — No Reflection

```kotlin
@Serializable
data class User(val id: Int, val name: String, val email: String)
```

The Kotlin serialization plugin generates JSON code at **compile time**.
No runtime reflection overhead. Works on Android, JVM, and native.

```bash
# GET /users
# [{"id":1,"name":"Alice","email":"alice@example.com"},...]

# POST /users with {"name":"Carol","email":"carol@example.com"}
# {"id":3,"name":"Carol","email":"carol@example.com"}
```

---

# Ktor — build.gradle.kts

```kotlin
plugins {
    kotlin("jvm") version "2.1.0"
    kotlin("plugin.serialization") version "2.1.0"
    application
}

val ktorVersion = "2.3.12"
dependencies {
    implementation("io.ktor:ktor-server-core:$ktorVersion")
    implementation("io.ktor:ktor-server-netty:$ktorVersion")
    implementation("io.ktor:ktor-server-content-negotiation:$ktorVersion")
    implementation("io.ktor:ktor-serialization-kotlinx-json:$ktorVersion")
}

application { mainClass.set("KtorServerKt") }
```

---

# Android — ViewModel + StateFlow

```kotlin
sealed class UiState {
    object Loading                       : UiState()
    data class Success(val users: List<User>) : UiState()
    data class Error(val message: String)    : UiState()
}

class UserViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init { loadUsers() }

    fun loadUsers() {
        viewModelScope.launch {          // Episode 6 coroutines
            _uiState.value = UiState.Loading
            try {
                _uiState.value = UiState.Success(fetchUsers())
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Error")
            }
        }
    }
}
```

---

# Android — Jetpack Compose UI

```kotlin
@Composable
fun UserScreen(viewModel: UserViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {       // sealed class + Episode 4 when
        is UiState.Loading ->
            CircularProgressIndicator()

        is UiState.Success ->
            LazyColumn {
                items(state.users) { user -> UserCard(user) }
            }

        is UiState.Error ->
            Column {
                Text("Error: ${state.message}")
                Button(onClick = { viewModel.loadUsers() }) { Text("Retry") }
            }
    }
}
```

---

# How Everything Connects

| Episode | Android | Ktor |
|---|---|---|
| 2 Null Safety | `UiState.Error(msg: String?)` | Request param `?.toIntOrNull()` |
| 3 Lambdas | `onClick = { }`, `setContent { }` | `routing { get("/") { } }` |
| 4 Sealed Classes | `sealed class UiState` | `sealed class ApiError` |
| 5 Collections | `items(state.users)` | `users.find { it.id == id }` |
| 6 Coroutines | `viewModelScope.launch` | Every handler is a `suspend` lambda |

---

# Where to Go Next

**Android**
- Jetpack Compose — complete UI toolkit
- Room — SQLite with coroutines
- Retrofit — HTTP client
- Hilt — dependency injection

**Ktor / Backend**
- Authentication & sessions
- WebSockets
- Exposed — Kotlin SQL framework
- Arrow — functional programming

**Cross-platform**
- Kotlin Multiplatform (KMP) — share code between Android, iOS, JVM

---

# Series Recap

| # | Topic | You learned |
|---|---|---|
| 1 | Setup | `fun main`, `println`, compile and run |
| 2 | Null Safety | `val`/`var`, `?.`, `?:`, `!!`, `let` |
| 3 | Functions | Defaults, lambdas, extensions, higher-order |
| 4 | Classes | `data class`, `sealed class`, `companion object` |
| 5 | Collections | `filter`, `map`, `fold`, `groupBy`, sequences |
| 6 | Coroutines | `launch`, `async`, `withContext`, structured concurrency |
| 7 | Real world | Android ViewModel + StateFlow; Ktor REST API |

---

# Thank You

**The Debugger Diary** — Kotlin from Scratch

All code is in the GitHub repo. Each episode folder has:
- `slides.md` — open with Marp for VS Code
- `notes.md` — full reference with source code
- `code/` — runnable Kotlin files

_"Understand the tools, not just the syntax."_
