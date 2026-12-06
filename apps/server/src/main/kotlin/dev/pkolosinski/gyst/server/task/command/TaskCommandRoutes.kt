package dev.pkolosinski.gyst.server.task.command

import arrow.core.Either
import arrow.core.left
import arrow.core.raise.either
import arrow.core.raise.ensure
import arrow.core.right
import dev.pkolosinski.gyst.core.task.TaskCommandResult
import dev.pkolosinski.gyst.core.task.TaskFacade
import dev.pkolosinski.gyst.core.task.TaskId
import dev.pkolosinski.gyst.server.shared.HttpProblem
import dev.pkolosinski.gyst.server.shared.ULID_PATTERN
import dev.pkolosinski.gyst.server.shared.badRequest
import dev.pkolosinski.gyst.server.shared.preconditionRequired
import dev.pkolosinski.gyst.server.shared.receiveBody
import dev.pkolosinski.gyst.server.shared.respondProblem
import dev.pkolosinski.gyst.server.task.dto.TaskInputDto
import dev.pkolosinski.gyst.server.task.dto.TaskPatchDto
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.RoutingCall
import io.ktor.server.routing.delete
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import kotlinx.serialization.json.JsonObject
import java.time.Clock

fun Application.taskCommandRoutes(facade: TaskFacade, clock: Clock) {
    routing {
        route("/api/tasks") {
            post {
                val now = clock.instant()
                either {
                    val input = call.receiveBody<TaskInputDto>().bind()
                    facade.create(input.toDomain(), now)
                        .mapLeft { it.toHttpProblem() }
                        .bind()
                }
                    .fold(
                        ifLeft = { call.respondProblem(it) },
                        ifRight = {
                            call.response.header(HttpHeaders.Location, "/api/tasks/${it.id.value}")
                            call.respondVersion(it.version, HttpStatusCode.Created)
                        },
                    )
            }

            route("/{taskId}") {
                put {
                    either {
                        val id = call.taskId().bind()
                        val version = call.expectedVersion().bind()
                        val input = call.receiveBody<TaskInputDto>().bind()
                        facade.update(id, version, input.toDomain())
                            .mapLeft { it.toHttpProblem() }
                            .bind()
                    }.respondUpdated(call)
                }

                patch {
                    either {
                        val id = call.taskId().bind()
                        val version = call.expectedVersion().bind()
                        val body = call.receiveBody<JsonObject>().bind()
                        ensure(body.isNotEmpty()) {
                            badRequest("The patch must contain at least one property.")
                        }
                        val patch = Either.catch { TaskPatchDto.toDomain(body) }
                            .mapLeft { badRequest("The provided request body is invalid, cause: ${it.message}") }
                            .bind()
                        facade.patch(id, version, patch)
                            .mapLeft { it.toHttpProblem() }
                            .bind()
                    }.respondUpdated(call)
                }

                delete {
                    either {
                        val id = call.taskId().bind()
                        val version = call.expectedVersion().bind()
                        facade.archive(id, version)
                            .mapLeft { it.toHttpProblem() }
                            .bind()
                    }.fold(
                        ifLeft = { call.respondProblem(it) },
                        ifRight = { call.respond(HttpStatusCode.NoContent) },
                    )
                }
            }
        }
    }
}

private suspend fun Either<HttpProblem, TaskCommandResult>.respondUpdated(call: RoutingCall) =
    fold(
        ifLeft = { call.respondProblem(it) },
        ifRight = { call.respondVersion(it.version, HttpStatusCode.NoContent) },
    )

private val ulidRegex = Regex("^$ULID_PATTERN$")
private val etagRegex = Regex("^\"([0-9]+)\"$")

private fun RoutingCall.taskId(): Either<HttpProblem, TaskId> {
    val value = parameters["taskId"].orEmpty()
    return if (ulidRegex.matches(value)) {
        TaskId(value).right()
    } else {
        badRequest("The task ID must be a canonical ULID.").left()
    }
}

private fun RoutingCall.expectedVersion(): Either<HttpProblem, Long> {
    val header = request.headers[HttpHeaders.IfMatch]
        ?: return preconditionRequired("The If-Match header is required.").left()
    val version = etagRegex.matchEntire(header)?.groupValues?.get(1)?.toLongOrNull()
        ?: return badRequest("The If-Match header must be a strong ETag such as \"3\".").left()
    return version.right()
}

private suspend fun RoutingCall.respondVersion(version: Long, status: HttpStatusCode) {
    response.header(HttpHeaders.ETag, "\"$version\"")
    respond(status)
}
