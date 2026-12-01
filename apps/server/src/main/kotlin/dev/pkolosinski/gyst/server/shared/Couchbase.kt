package dev.pkolosinski.gyst.server.shared

import com.couchbase.client.kotlin.Bucket
import com.couchbase.client.kotlin.Cluster
import com.couchbase.client.kotlin.codec.KotlinxSerializationJsonSerializer
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationStopped
import io.ktor.server.config.property
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class CouchbaseProperties(
    val url: String,
    val username: String,
    val password: String,
    val bucket: String,
)

/** Connects to Couchbase using the `couchbase` config and disconnects when the application stops. */
fun Application.connectCouchbase(): Bucket {
    val properties = property<CouchbaseProperties>("couchbase")
    val cluster = Cluster.connect(properties.url, properties.username, properties.password) {
        jsonSerializer = KotlinxSerializationJsonSerializer(Json { explicitNulls = false })
    }

    monitor.subscribe(ApplicationStopped) { runBlocking { cluster.disconnect() } }

    return cluster.bucket(properties.bucket)
}
