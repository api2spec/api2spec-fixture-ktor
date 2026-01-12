package com.api2spec.fixture

import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.request.*
import io.ktor.http.*
import kotlinx.serialization.Serializable

fun main() {
    embeddedServer(Netty, port = 8080, module = Application::module).start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) {
        json()
    }

    routing {
        healthRoutes()
        userRoutes()
        postRoutes()
    }
}

@Serializable
data class HealthStatus(val status: String, val version: String)

@Serializable
data class User(val id: Int, val name: String, val email: String)

@Serializable
data class Post(val id: Int, val userId: Int, val title: String, val body: String)

fun Route.healthRoutes() {
    get("/health") {
        call.respond(HealthStatus("ok", "0.1.0"))
    }
    get("/health/ready") {
        call.respond(HealthStatus("ready", "0.1.0"))
    }
}

fun Route.userRoutes() {
    route("/users") {
        get {
            call.respond(listOf(
                User(1, "Alice", "alice@example.com"),
                User(2, "Bob", "bob@example.com")
            ))
        }
        get("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull() ?: return@get call.respond(HttpStatusCode.BadRequest)
            call.respond(User(id, "Sample User", "user@example.com"))
        }
        post {
            val user = call.receive<User>()
            call.respond(HttpStatusCode.Created, User(1, user.name, user.email))
        }
        put("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull() ?: return@put call.respond(HttpStatusCode.BadRequest)
            val user = call.receive<User>()
            call.respond(User(id, user.name, user.email))
        }
        delete("/{id}") {
            call.respond(HttpStatusCode.NoContent)
        }
        get("/{userId}/posts") {
            val userId = call.parameters["userId"]?.toIntOrNull() ?: return@get call.respond(HttpStatusCode.BadRequest)
            call.respond(listOf(Post(1, userId, "User Post", "Content")))
        }
    }
}

fun Route.postRoutes() {
    route("/posts") {
        get {
            call.respond(listOf(
                Post(1, 1, "First Post", "Hello world"),
                Post(2, 1, "Second Post", "Another post")
            ))
        }
        get("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull() ?: return@get call.respond(HttpStatusCode.BadRequest)
            call.respond(Post(id, 1, "Sample Post", "Post body"))
        }
        post {
            val post = call.receive<Post>()
            call.respond(HttpStatusCode.Created, Post(1, post.userId, post.title, post.body))
        }
    }
}
