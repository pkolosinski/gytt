package dev.pkolosinski.gyst.server.task

import com.couchbase.client.kotlin.Bucket
import dev.pkolosinski.gyst.core.task.TaskWriteStore
import dev.pkolosinski.gyst.server.shared.CouchbaseClient
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import kotlinx.serialization.json.Json

internal class TaskModuleDependencies(couchbase: Bucket) {
    val taskWriteStore: TaskWriteStore

    init {
        val couchbaseClient = CouchbaseClient(couchbase.collection(TASKS_COLLECTION))
        taskWriteStore = CouchbaseTaskWriteStore(couchbaseClient)
    }
}

fun Application.taskModule(couchbase: Bucket) {
    install(ContentNegotiation) {
        json(Json { explicitNulls = false })
    }
    val dependencies = TaskModuleDependencies(couchbase)
    taskRoutes(dependencies.taskWriteStore)
}
