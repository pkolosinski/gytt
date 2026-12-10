package gyst.server.modules.ping

import gyst.contract.UpsertPingRequest
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import javax.sql.DataSource

fun Route.pingRoutes(dataSource: DataSource) {
    val repository = PingRepository(dataSource)

    route("/api/pings") {
        get {
            call.respond(repository.list())
        }
        put("/{id}") {
            val id = call.parameters["id"] ?: return@put call.respond(HttpStatusCode.BadRequest)
            val request = call.receive<UpsertPingRequest>()
            if (request.message.isBlank()) {
                return@put call.respond(HttpStatusCode.BadRequest)
            }
            call.respond(repository.upsert(id, request))
        }
        delete("/{id}") {
            val id = call.parameters["id"] ?: return@delete call.respond(HttpStatusCode.BadRequest)
            repository.delete(id)
            call.respond(HttpStatusCode.NoContent)
        }
    }
}
