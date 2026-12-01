package dev.pkolosinski.gyst.server

import dev.pkolosinski.gyst.server.shared.connectCouchbase
import dev.pkolosinski.gyst.server.task.taskModule
import io.ktor.server.application.Application
import io.ktor.server.http.content.staticResources
import io.ktor.server.netty.EngineMain
import io.ktor.server.routing.routing

fun main(args: Array<String>) = EngineMain.main(args)

fun Application.rootModule() {
    val couchbase = connectCouchbase()

    taskModule(couchbase)

    routing {
        staticResources("/", "web")
    }
}
