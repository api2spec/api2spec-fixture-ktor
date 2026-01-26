package com.api2spec.fixture

import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.testing.*
import kotlin.test.*

class HealthRoutesTest {

    @Test
    fun `GET health returns status ok`() = testApplication {
        application { module() }

        val response = client.get("/health")

        assertEquals(HttpStatusCode.OK, response.status)
        val body = response.bodyAsText()
        assertTrue(body.contains("ok"))
        assertTrue(body.contains("0.1.0"))
    }

    @Test
    fun `GET health ready returns ready status`() = testApplication {
        application { module() }

        val response = client.get("/health/ready")

        assertEquals(HttpStatusCode.OK, response.status)
        val body = response.bodyAsText()
        assertTrue(body.contains("ready"))
    }
}

class UserRoutesTest {

    @Test
    fun `GET users returns list of users`() = testApplication {
        application { module() }

        val response = client.get("/users")

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(ContentType.Application.Json, response.contentType()?.withoutParameters())
        val body = response.bodyAsText()
        assertTrue(body.contains("Alice"))
        assertTrue(body.contains("Bob"))
    }

    @Test
    fun `GET users by id returns user`() = testApplication {
        application { module() }

        val response = client.get("/users/42")

        assertEquals(HttpStatusCode.OK, response.status)
        val body = response.bodyAsText()
        assertTrue(body.contains("42"))
        assertTrue(body.contains("Sample User"))
    }

    @Test
    fun `GET users by invalid id returns bad request`() = testApplication {
        application { module() }

        val response = client.get("/users/invalid")

        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun `POST users creates user and returns 201`() = testApplication {
        application { module() }
        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val response = client.post("/users") {
            contentType(ContentType.Application.Json)
            setBody(User(0, "Test User", "test@example.com"))
        }

        assertEquals(HttpStatusCode.Created, response.status)
        val body = response.bodyAsText()
        assertTrue(body.contains("Test User"))
        assertTrue(body.contains("test@example.com"))
    }

    @Test
    fun `POST users with invalid JSON returns 400`() = testApplication {
        application { module() }

        val response = client.post("/users") {
            contentType(ContentType.Application.Json)
            setBody("{ invalid json }")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun `PUT users by id updates user`() = testApplication {
        application { module() }
        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val response = client.put("/users/5") {
            contentType(ContentType.Application.Json)
            setBody(User(5, "Updated User", "updated@example.com"))
        }

        assertEquals(HttpStatusCode.OK, response.status)
        val body = response.bodyAsText()
        assertTrue(body.contains("Updated User"))
        assertTrue(body.contains("5"))
    }

    @Test
    fun `PUT users with invalid id returns bad request`() = testApplication {
        application { module() }
        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val response = client.put("/users/invalid") {
            contentType(ContentType.Application.Json)
            setBody(User(0, "Test", "test@example.com"))
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun `DELETE users by id returns no content`() = testApplication {
        application { module() }

        val response = client.delete("/users/1")

        assertEquals(HttpStatusCode.NoContent, response.status)
    }

    @Test
    fun `GET user posts returns posts for user`() = testApplication {
        application { module() }

        val response = client.get("/users/10/posts")

        assertEquals(HttpStatusCode.OK, response.status)
        val body = response.bodyAsText()
        assertTrue(body.contains("10"))
        assertTrue(body.contains("User Post"))
    }

    @Test
    fun `GET user posts with invalid userId returns bad request`() = testApplication {
        application { module() }

        val response = client.get("/users/invalid/posts")

        assertEquals(HttpStatusCode.BadRequest, response.status)
    }
}

class PostRoutesTest {

    @Test
    fun `GET posts returns list of posts`() = testApplication {
        application { module() }

        val response = client.get("/posts")

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(ContentType.Application.Json, response.contentType()?.withoutParameters())
        val body = response.bodyAsText()
        assertTrue(body.contains("First Post"))
        assertTrue(body.contains("Second Post"))
    }

    @Test
    fun `GET post by id returns post`() = testApplication {
        application { module() }

        val response = client.get("/posts/99")

        assertEquals(HttpStatusCode.OK, response.status)
        val body = response.bodyAsText()
        assertTrue(body.contains("99"))
        assertTrue(body.contains("Sample Post"))
    }

    @Test
    fun `GET post by invalid id returns bad request`() = testApplication {
        application { module() }

        val response = client.get("/posts/notanumber")

        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun `POST posts creates post and returns 201`() = testApplication {
        application { module() }
        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val response = client.post("/posts") {
            contentType(ContentType.Application.Json)
            setBody(Post(0, 5, "New Post Title", "New post body content"))
        }

        assertEquals(HttpStatusCode.Created, response.status)
        val body = response.bodyAsText()
        assertTrue(body.contains("New Post Title"))
        assertTrue(body.contains("New post body content"))
    }

    @Test
    fun `POST posts with invalid JSON returns 400`() = testApplication {
        application { module() }

        val response = client.post("/posts") {
            contentType(ContentType.Application.Json)
            setBody("not valid json at all")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
    }
}

class NotFoundTest {

    @Test
    fun `GET nonexistent route returns 404`() = testApplication {
        application { module() }

        val response = client.get("/nonexistent/route")

        assertEquals(HttpStatusCode.NotFound, response.status)
    }
}
