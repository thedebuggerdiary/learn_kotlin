# Episode 7 — Kotlin for Android & Ktor

**Series:** Kotlin from Scratch
**Channel:** The Debugger Diary
**Prerequisites:** Episode 6 (Coroutines — Async Made Easy)

---

## Episode Overview

With the language fundamentals covered, this episode shows Kotlin in its two most popular real-world environments: Android development and server-side development with Ktor. You do not need to master both tracks — choose the one that matches your goals. The episode covers Android's ViewModel + StateFlow pattern (the modern, coroutine-native approach) and Ktor (JetBrains' lightweight HTTP framework). Both tracks demonstrate how everything from Episodes 1–6 comes together in a real project.

---

## Section 1: Two Tracks — Choosing Your Path

**Android track — if you want to:**
- Build mobile apps for Android devices
- Work with the most popular mobile platform worldwide
- Use Jetpack Compose (modern declarative UI) or the traditional View system
- Leverage a massive ecosystem (Google Maps, Firebase, Play Store)

**Ktor track — if you want to:**
- Build REST APIs, web services, or microservices in Kotlin
- Stay on the JVM without the Android toolchain
- Write server-side Kotlin with the same coroutine model you learned in Episode 6
- Keep things lightweight (Ktor is ~10MB; no heavyweight framework)

**Both tracks share:** Gradle build system, coroutines, data classes, sealed classes, and all the patterns from Episodes 1–6.

---

## Section 2: Gradle — The Build System

Both Android and Ktor projects use Gradle. The modern way to write Gradle build files is Kotlin DSL (`.gradle.kts` files), which gives you autocomplete and type checking.

### Ktor project structure

```
ktor-demo/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
└── src/
    └── main/
        └── kotlin/
            └── KtorServer.kt
```

### `settings.gradle.kts`

```kotlin
rootProject.name = "ktor-demo"
```

### `build.gradle.kts` for Ktor

```kotlin
plugins {
    kotlin("jvm") version "2.1.0"
    kotlin("plugin.serialization") version "2.1.0"
    application
}

repositories {
    mavenCentral()
}

val ktorVersion = "2.3.12"

dependencies {
    implementation("io.ktor:ktor-server-core:$ktorVersion")
    implementation("io.ktor:ktor-server-netty:$ktorVersion")
    implementation("io.ktor:ktor-server-content-negotiation:$ktorVersion")
    implementation("io.ktor:ktor-serialization-kotlinx-json:$ktorVersion")
    implementation("ch.qos.logback:logback-classic:1.4.14")
}

application {
    mainClass.set("KtorServerKt")
}
```

---

## Section 3: Hello World with Ktor

Ktor uses coroutines throughout. Every request handler is a suspend lambda.

```kotlin
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.routing.*
import io.ktor.server.response.*
import io.ktor.http.*

fun main() {
    embeddedServer(Netty, port = 8080) {
        routing {
            get("/") {
                call.respondText("Hello from Ktor!", ContentType.Text.Plain)
            }
        }
    }.start(wait = true)
}
```

Start the server:
```bash
./gradlew run
```

Test it:
```bash
curl http://localhost:8080/
# Hello from Ktor!
```

---

## Section 4: JSON REST API with Ktor

A real API returns structured data. Ktor uses `kotlinx.serialization` for JSON.

### Define the data models

```kotlin
import kotlinx.serialization.Serializable

@Serializable
data class User(val id: Int, val name: String, val email: String)

@Serializable
data class CreateUserRequest(val name: String, val email: String)
```

`@Serializable` tells the Kotlin serialization plugin to generate JSON serialization code at compile time — no reflection needed.

### Configure the server

```kotlin
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.routing.*
import io.ktor.server.response.*
import io.ktor.server.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable

@Serializable
data class User(val id: Int, val name: String, val email: String)

@Serializable
data class CreateUserRequest(val name: String, val email: String)

val users = mutableListOf(
    User(1, "Alice", "alice@example.com"),
    User(2, "Bob",   "bob@example.com")
)
var nextId = 3

fun main() {
    embeddedServer(Netty, port = 8080) {
        install(ContentNegotiation) {
            json()  // register kotlinx.serialization JSON
        }

        routing {
            // GET /users — return all users
            get("/users") {
                call.respond(users)
            }

            // GET /users/{id} — return one user
            get("/users/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@get call.respond(HttpStatusCode.BadRequest, "Invalid ID")

                val user = users.find { it.id == id }
                    ?: return@get call.respond(HttpStatusCode.NotFound, "User not found")

                call.respond(user)
            }

            // POST /users — create a user
            post("/users") {
                val request = call.receive<CreateUserRequest>()
                val user = User(nextId++, request.name, request.email)
                users.add(user)
                call.respond(HttpStatusCode.Created, user)
            }

            // DELETE /users/{id} — delete a user
            delete("/users/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@delete call.respond(HttpStatusCode.BadRequest, "Invalid ID")

                val removed = users.removeIf { it.id == id }
                if (removed) {
                    call.respond(HttpStatusCode.NoContent)
                } else {
                    call.respond(HttpStatusCode.NotFound, "User not found")
                }
            }
        }
    }.start(wait = true)
}
```

Test the API:

```bash
# List all users
curl http://localhost:8080/users

# Get one user
curl http://localhost:8080/users/1

# Create a user
curl -X POST http://localhost:8080/users \
     -H "Content-Type: application/json" \
     -d '{"name":"Carol","email":"carol@example.com"}'

# Delete a user
curl -X DELETE http://localhost:8080/users/2
```

---

## Section 5: Android Track — Modern Architecture

The modern Android architecture uses:
- **ViewModel** — holds UI state, survives configuration changes (screen rotation)
- **StateFlow** — observable state stream, coroutine-native alternative to LiveData
- **Jetpack Compose** — declarative UI (like React for Android)

### Gradle for Android

```kotlin
// app/build.gradle.kts
plugins {
    id("com.android.application")
    kotlin("android")
}

android {
    compileSdk = 34
    defaultConfig {
        applicationId = "com.example.myapp"
        minSdk = 26
        targetSdk = 34
    }
}

dependencies {
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.0")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
}
```

### ViewModel with StateFlow

```kotlin
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class User(val id: Int, val name: String, val email: String)

sealed class UiState {
    object Loading : UiState()
    data class Success(val users: List<User>) : UiState()
    data class Error(val message: String) : UiState()
}

class UserViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val users = fetchUsersFromNetwork()  // suspend fun
                _uiState.value = UiState.Success(users)
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    private suspend fun fetchUsersFromNetwork(): List<User> {
        kotlinx.coroutines.delay(1000)  // simulated network call
        return listOf(
            User(1, "Alice", "alice@example.com"),
            User(2, "Bob",   "bob@example.com")
        )
    }
}
```

### Jetpack Compose UI

```kotlin
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class MainActivity : ComponentActivity() {
    private val viewModel: UserViewModel by viewModels()

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                UserScreen(viewModel)
            }
        }
    }
}

@Composable
fun UserScreen(viewModel: UserViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (val state = uiState) {
            is UiState.Loading ->
                CircularProgressIndicator()

            is UiState.Success ->
                LazyColumn {
                    items(state.users) { user ->
                        UserCard(user)
                    }
                }

            is UiState.Error ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Error: ${state.message}")
                    Button(onClick = { viewModel.loadUsers() }) {
                        Text("Retry")
                    }
                }
        }
    }
}

@Composable
fun UserCard(user: User) {
    Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = user.name, style = MaterialTheme.typography.titleMedium)
            Text(text = user.email, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
```

---

## Section 6: How Everything Connects

Looking back at the series through the lens of this episode:

| Episode | Android | Ktor |
|---|---|---|
| 1 — Hello World | `fun main()` in any JVM module | Server entry point |
| 2 — Null Safety | `UiState.Error(message: String?)` | Request param validation |
| 3 — Lambdas | `setContent { }`, `onClick = { }` | `routing { get("/") { } }` |
| 4 — Sealed Classes | `sealed class UiState` | `sealed class ApiError` |
| 5 — Collections | `items(state.users)` | Return `List<User>` from endpoint |
| 6 — Coroutines | `viewModelScope.launch`, `StateFlow` | Every request handler is a suspend lambda |

---

## Section 7: Where to Go Next

### Android
- **Jetpack Compose** — complete UI toolkit. Start with the official Compose tutorial.
- **Room** — SQLite database with Kotlin coroutine support
- **Retrofit + OkHttp** — HTTP client for real network calls
- **Hilt** — dependency injection for Android

### Kotlin/Backend
- **Ktor** — continue with authentication, WebSockets, testing
- **Exposed** — Kotlin SQL framework from JetBrains
- **Arrow** — functional programming library (Option, Either, validation)
- **Spring Boot with Kotlin** — if you need a more feature-complete framework

### Cross-platform
- **Kotlin Multiplatform (KMP)** — share Kotlin code between Android, iOS, and JVM backends
- **Compose Multiplatform** — share Compose UI across Android, iOS, Desktop

---

## Key Takeaways

- Both Android and Ktor use Gradle with Kotlin DSL (`.gradle.kts`)
- Ktor: `embeddedServer(Netty, port = 8080) { routing { get("/") { } } }`
- Every Ktor route handler is a suspend lambda — coroutines are the default
- `@Serializable` + `ContentNegotiation { json() }` for automatic JSON serialization
- Android: ViewModel holds state; `viewModelScope.launch` for coroutines
- `StateFlow` + `sealed class UiState` — the modern observable state pattern
- `sealed class UiState { Loading, Success, Error }` — exhaustive `when` in Compose
- Everything from Episodes 1–6 — null safety, lambdas, data classes, sealed classes, coroutines — is used in production Android and Ktor code

---

## Further Reading

- ktor.io/docs — Ktor documentation
- developer.android.com/jetpack/compose — Jetpack Compose guides
- developer.android.com/topic/architecture — Android app architecture
- kotlinlang.org/docs/multiplatform — Kotlin Multiplatform
