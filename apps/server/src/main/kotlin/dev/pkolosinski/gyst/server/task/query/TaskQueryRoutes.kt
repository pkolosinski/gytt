package dev.pkolosinski.gyst.server.task.query

import dev.pkolosinski.gyst.core.common.DataAccessError
import dev.pkolosinski.gyst.server.task.TaskModuleDependencies
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.response.respond
import io.ktor.server.routing.RoutingCall
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import java.time.LocalDate
import java.time.format.DateTimeParseException

fun Application.taskQueryRoutes(dependencies: TaskModuleDependencies) {
    val readStore = dependencies.taskReadStore

    routing {
        route("/api/tasks") {
            get {
                val from = call.requireDate("from")
                val to = call.requireDate("to")

                if (from > to) throw BadRequestException("'from' must not be after 'to'")

                readStore.list(from, to).fold(
                    {
                        val status = when (it) {
                            is DataAccessError.IOFailure -> HttpStatusCode.ServiceUnavailable
                            else -> HttpStatusCode.InternalServerError
                        }
                        call.respond(status)
                    },
                    { call.respond(HttpStatusCode.OK, it) },
                )
            }
        }
    }
}

private fun RoutingCall.requireDate(name: String): LocalDate {
    val value =
        queryParameters[name] ?: throw BadRequestException("Missing query parameter '$name'")
    return try {
        LocalDate.parse(value)
    } catch (e: DateTimeParseException) {
        throw BadRequestException("Query parameter '$name' must be an ISO date", e)
    }
}
