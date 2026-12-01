package dev.pkolosinski.gyst.server.task

import com.github.f4b6a3.ulid.UlidCreator
import dev.pkolosinski.gyst.core.task.TaskWriteStore
import dev.pkolosinski.gyst.server.task.dto.TaskInputDto
import dev.pkolosinski.gyst.server.task.dto.TaskPatchDto
import dev.pkolosinski.gyst.server.task.dto.TaskResponseDto
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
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

internal fun Application.taskRoutes(writeStore: TaskWriteStore) {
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
                    val patch = call.receive<TaskPatchDto>()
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
