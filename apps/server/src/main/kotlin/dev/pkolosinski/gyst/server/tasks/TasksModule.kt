package dev.pkolosinski.gyst.server.tasks

import com.github.f4b6a3.ulid.UlidCreator
import dev.pkolosinski.gyst.server.tasks.dto.TaskInputDto
import dev.pkolosinski.gyst.server.tasks.dto.TaskPatchRequestDto
import dev.pkolosinski.gyst.server.tasks.dto.TaskResponseDto
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.request.receive
import io.ktor.server.request.requireHeader
import io.ktor.server.request.requirePathParameter
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.RoutingCall
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json

fun Application.tasksModule() {
    install(ContentNegotiation) {
        json(Json { explicitNulls = false })
    }
    routing {
        route("/api/tasks") {
            get {
                val from = call.queryParameters["from"]
                val to = call.queryParameters["to"]
                call.respond(HttpStatusCode.OK, emptyList<TaskResponseDto>())
            }

            post {
                val input = call.receive<TaskInputDto>()
                val id = UlidCreator.getUlid().toString()
                call.response.header(HttpHeaders.Location, "/api/tasks/$id")
                call.respondVersion(1, HttpStatusCode.Created)
            }

            route("/{taskId}") {
                put {
                    val taskId = call.requirePathParameter("taskId")
                    val version = call.ifMatchVersion()
                    val input = call.receive<TaskInputDto>()
                    call.respondVersion(version + 1, HttpStatusCode.NoContent)
                }

                patch {
                    val taskId = call.requirePathParameter("taskId")
                    val version = call.ifMatchVersion()
                    val patch = call.receive<TaskPatchRequestDto>()
                    call.respondVersion(version + 1, HttpStatusCode.NoContent)
                }

                delete {
                    val taskId = call.requirePathParameter("taskId")
                    val version = call.ifMatchVersion()
                    call.respond(HttpStatusCode.NoContent)
                }
            }
        }
    }
}

private fun RoutingCall.ifMatchVersion(): Long =
    requireHeader(HttpHeaders.IfMatch).trim('"').toLong()

private suspend fun RoutingCall.respondVersion(version: Long, status: HttpStatusCode) {
    response.header(HttpHeaders.ETag, "\"$version\"")
    respond(status)
}
