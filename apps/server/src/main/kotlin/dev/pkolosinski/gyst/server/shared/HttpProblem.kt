package dev.pkolosinski.gyst.server.shared

import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.RoutingCall
import kotlinx.serialization.Serializable

/** The RFC 9457 problem details object sent as the body of every error response. */
@Serializable
open class HttpProblem(
    val status: Int,
    val title: String,
    val detail: String? = null,
)

fun badRequest(detail: String? = null) = HttpProblem(
    status = 400,
    title = "Bad request",
    detail = detail,
)

fun preconditionRequired(detail: String? = null) = HttpProblem(
    status = 428,
    title = "Precondition required",
    detail = detail,
)

fun internalServerError(detail: String? = null) = HttpProblem(
    status = 500,
    title = "Internal server error",
    detail = detail,
)

suspend fun RoutingCall.respondProblem(problem: HttpProblem) {
    response.header(HttpHeaders.ContentType, ContentType.Application.ProblemJson.toString())
    respond(HttpStatusCode.fromValue(problem.status), problem)
}
