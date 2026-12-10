package gyst.android

import com.powersync.PowerSyncDatabase
import com.powersync.connectors.Authenticator
import com.powersync.db.crud.UpdateType
import gyst.contract.TokenResponse
import gyst.contract.UpsertPingRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.delete
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class GystSyncClient(
    private val serverUrl: String,
    private val httpClient: HttpClient = defaultHttpClient(),
) : Authenticator {
    override suspend fun resolveCredentials(): String {
        val response = httpClient.post("$serverUrl/api/auth/token").body<TokenResponse>()
        return response.token
    }

    suspend fun uploadData(database: PowerSyncDatabase) {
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

    companion object {
        fun defaultHttpClient(): HttpClient = HttpClient(OkHttp) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }
    }
}
