package gyst.synctest

import com.powersync.DatabaseDriverFactory
import com.powersync.PowerSyncDatabase
import com.powersync.connectors.Authenticator
import com.powersync.db.crud.UpdateType
import com.powersync.db.schema.Column
import com.powersync.db.schema.Schema
import com.powersync.db.schema.Table
import gyst.contract.PingDto
import gyst.contract.TokenResponse
import gyst.contract.UpsertPingRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.util.UUID
import kotlin.time.Duration.Companion.seconds

class SyncScenarioTest {
    private val serverUrl = System.getenv("SERVER_URL") ?: "http://localhost:8080"
    private val powerSyncUrl = System.getenv("POWERSYNC_URL") ?: "http://localhost:8081"

    private val schema =
        Schema(
            listOf(
                Table(
                    name = "pings",
                    columns =
                    listOf(
                        Column.text("message"),
                        Column.integer("updated_at"),
                    ),
                ),
            ),
        )

    private val httpClient =
        HttpClient(OkHttp) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }

    private val authenticator =
        object : Authenticator {
            override suspend fun resolveCredentials(): String =
                httpClient.post("$serverUrl/api/auth/token").body<TokenResponse>().token
        }

    private suspend fun uploadData(database: PowerSyncDatabase) {
        val transaction = database.getNextCrudTransaction() ?: return
        for (entry in transaction.crud) {
            if (entry.table != "pings") continue
            when (entry.op) {
                UpdateType.PUT, UpdateType.PATCH -> {
                    val data = entry.opData ?: emptyMap()
                    val message = data["message"] ?: ""
                    val updatedAt = data["updated_at"]?.toLongOrNull() ?: System.currentTimeMillis()
                    httpClient.put("$serverUrl/api/pings/${entry.id}") {
                        contentType(ContentType.Application.Json)
                        setBody(UpsertPingRequest(message = message, updatedAt = updatedAt))
                    }
                }
                UpdateType.DELETE -> {
                    httpClient.delete("$serverUrl/api/pings/${entry.id}")
                }
            }
        }
        transaction.complete(null)
    }

    private fun openClient(name: String): PowerSyncDatabase {
        val dir = Files.createTempDirectory("gyst-sync-$name").toAbsolutePath().toString()
        return PowerSyncDatabase(
            factory = DatabaseDriverFactory(),
            schema = schema,
            dbFilename = "$name.db",
            dbDirectory = dir,
        )
    }

    private fun watchPings(db: PowerSyncDatabase) =
        db.watch("SELECT id, message, updated_at FROM pings") { cursor ->
            PingDto(
                id = cursor.getString(0) ?: "",
                message = cursor.getString(1) ?: "",
                updatedAt = cursor.getLong(2) ?: 0L,
            )
        }

    @Test
    fun `offline write syncs to second client and web, and conflicts converge via LWW`() =
        runBlocking {
            val clientA = openClient("client-a")
            val clientB = openClient("client-b")
            val pingId = UUID.randomUUID().toString()
            val baseTime = System.currentTimeMillis()

            try {
                // 1. Client B is online; Client A is offline.
                clientB.connect(
                    endpoint = powerSyncUrl,
                    authenticator = authenticator,
                    uploader = { uploadData(it) },
                )
                withTimeout(30.seconds) {
                    clientB.waitForFirstSync()
                }

                // 2. Client A writes while offline.
                clientA.execute(
                    sql = "INSERT INTO pings (id, message, updated_at) VALUES (?, ?, ?)",
                    parameters = listOf(pingId, "created-offline", baseTime),
                )

                val webBefore = httpClient.get("$serverUrl/api/pings").body<List<PingDto>>()
                assertFalse(
                    webBefore.any {
                        it.id == pingId
                    },
                    "Offline write must not appear on web before reconnect",
                )

                // 3. Client A reconnects -> change uploads and streams to Client B + Web.
                clientA.connect(
                    endpoint = powerSyncUrl,
                    authenticator = authenticator,
                    uploader = { uploadData(it) },
                )

                withTimeout(30.seconds) {
                    watchPings(clientB).first { list ->
                        list.any { it.id == pingId && it.message == "created-offline" }
                    }
                }

                val webAfterSync = httpClient.get("$serverUrl/api/pings").body<List<PingDto>>()
                assertTrue(
                    webAfterSync.any { it.id == pingId && it.message == "created-offline" },
                    "Synced ping must appear on web API",
                )

                // 4. Conflict scenario: both clients disconnect and edit the same ping.
                clientA.disconnect()
                clientB.disconnect()

                clientA.execute(
                    sql = "UPDATE pings SET message = ?, updated_at = ? WHERE id = ?",
                    parameters = listOf("edit-from-A-older", baseTime + 1_000, pingId),
                )
                clientB.execute(
                    sql = "UPDATE pings SET message = ?, updated_at = ? WHERE id = ?",
                    parameters = listOf("edit-from-B-newer", baseTime + 2_000, pingId),
                )

                // Reconnect A first (older write), then B (newer write).
                clientA.connect(
                    endpoint = powerSyncUrl,
                    authenticator = authenticator,
                    uploader = { uploadData(it) },
                )
                clientB.connect(
                    endpoint = powerSyncUrl,
                    authenticator = authenticator,
                    uploader = { uploadData(it) },
                )

                withTimeout(30.seconds) {
                    watchPings(clientA).first { list ->
                        list.any { it.id == pingId && it.message == "edit-from-B-newer" }
                    }
                    watchPings(clientB).first { list ->
                        list.any { it.id == pingId && it.message == "edit-from-B-newer" }
                    }
                }

                val webAfterConflict = httpClient.get("$serverUrl/api/pings").body<List<PingDto>>()
                val converged = webAfterConflict.first { it.id == pingId }
                assertEquals("edit-from-B-newer", converged.message)
                assertEquals(baseTime + 2_000, converged.updatedAt)
            } finally {
                runCatching { httpClient.delete("$serverUrl/api/pings/$pingId") }
                runCatching { clientA.close() }
                runCatching { clientB.close() }
                httpClient.close()
            }
        }
}
