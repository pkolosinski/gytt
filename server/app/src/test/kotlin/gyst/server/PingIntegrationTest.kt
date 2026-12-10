package gyst.server

import gyst.contract.HealthResponse
import gyst.contract.PingDto
import gyst.contract.TokenResponse
import gyst.contract.UpsertPingRequest
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.testing.testApplication
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import javax.sql.DataSource

@Testcontainers
class PingIntegrationTest {
    companion object {
        @Container
        @JvmStatic
        val postgres: PostgreSQLContainer =
            PostgreSQLContainer("postgres:16-alpine")
                .withDatabaseName("gyst_test")
                .withUsername("gyst")
                .withPassword("gyst")
                .withCommand("postgres", "-c", "wal_level=logical")

        lateinit var dataSource: DataSource

        @BeforeAll
        @JvmStatic
        fun setUp() {
            dataSource = createDataSource(postgres.jdbcUrl, postgres.username, postgres.password)
            migrateDatabase(dataSource)
        }
    }

    @Test
    fun `health, auth jwks and token endpoints work`() = testApplication {
        application { gystModule(dataSource) }
        val client =
            createClient {
                install(ContentNegotiation) { json() }
            }

        val health = client.get("/health")
        assertEquals(HttpStatusCode.OK, health.status)
        assertEquals(HealthResponse("ok"), health.body<HealthResponse>())

        val jwks = client.get("/api/auth/jwks")
        assertEquals(HttpStatusCode.OK, jwks.status)
        assertEquals(1, jwks.body<JwksResponse>().keys.size)

        val token = client.post("/api/auth/token")
        assertEquals(HttpStatusCode.OK, token.status)
        val body = token.body<TokenResponse>()
        assertEquals("local-user", body.userId)
        assertTrue(body.token.split(".").size == 3)
    }

    @Test
    fun `pings support CRUD and last-write-wins by updatedAt`() = testApplication {
        application { gystModule(dataSource) }
        val client =
            createClient {
                install(ContentNegotiation) { json() }
            }

        val id = "ping-test-1"
        val created =
            client.put("/api/pings/$id") {
                contentType(ContentType.Application.Json)
                setBody(UpsertPingRequest(message = "first", updatedAt = 1000L))
            }
        assertEquals(HttpStatusCode.OK, created.status)
        assertEquals(PingDto(id, "first", 1000L), created.body<PingDto>())

        val stale =
            client.put("/api/pings/$id") {
                contentType(ContentType.Application.Json)
                setBody(UpsertPingRequest(message = "stale-write", updatedAt = 500L))
            }
        assertEquals(HttpStatusCode.OK, stale.status)
        assertEquals("first", stale.body<PingDto>().message)

        val newer =
            client.put("/api/pings/$id") {
                contentType(ContentType.Application.Json)
                setBody(UpsertPingRequest(message = "winner", updatedAt = 2000L))
            }
        assertEquals(HttpStatusCode.OK, newer.status)
        assertEquals("winner", newer.body<PingDto>().message)

        val listed = client.get("/api/pings").body<List<PingDto>>()
        assertTrue(listed.any { it.id == id && it.message == "winner" })

        val deleted = client.delete("/api/pings/$id")
        assertEquals(HttpStatusCode.NoContent, deleted.status)
    }
}
