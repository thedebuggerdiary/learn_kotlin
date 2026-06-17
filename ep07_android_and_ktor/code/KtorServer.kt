import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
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
            json()
        }

        routing {
            get("/") {
                call.respondText("Kotlin from Scratch — Ktor Demo", ContentType.Text.Plain)
            }

            get("/users") {
                call.respond(users)
            }

            get("/users/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@get call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                val user = users.find { it.id == id }
                    ?: return@get call.respond(HttpStatusCode.NotFound, "User not found")
                call.respond(user)
            }

            post("/users") {
                val request = call.receive<CreateUserRequest>()
                val user = User(nextId++, request.name, request.email)
                users.add(user)
                call.respond(HttpStatusCode.Created, user)
            }

            delete("/users/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@delete call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                val removed = users.removeIf { it.id == id }
                if (removed) call.respond(HttpStatusCode.NoContent)
                else call.respond(HttpStatusCode.NotFound, "User not found")
            }
        }
    }.start(wait = true)
}
