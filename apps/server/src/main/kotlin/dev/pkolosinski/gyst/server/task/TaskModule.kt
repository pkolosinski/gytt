package dev.pkolosinski.gyst.server.task

import com.couchbase.client.kotlin.Bucket
import dev.pkolosinski.gyst.server.task.command.taskCommandRoutes
import dev.pkolosinski.gyst.server.task.query.taskQueryRoutes
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import kotlinx.serialization.json.Json
import java.time.Clock

fun Application.taskModule(couchbase: Bucket) {
    install(ContentNegotiation) {
        json(Json { explicitNulls = false })
    }

    val dependencies = TaskModuleDependencies(couchbase)

    taskCommandRoutes(dependencies.taskFacade, Clock.systemUTC())
    taskQueryRoutes(dependencies)
}
