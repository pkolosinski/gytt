package dev.pkolosinski.gyst.server.shared

import arrow.core.Either
import io.ktor.server.request.receive
import io.ktor.server.routing.RoutingCall

suspend inline fun <reified T : Any> RoutingCall.receiveBody(): Either<HttpProblem, T> =
    Either.catch { receive<T>() }
        .mapLeft { badRequest("The provided request body is invalid, cause: ${it.message}") }
