package gyst.server

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import org.flywaydb.core.Flyway
import org.slf4j.LoggerFactory

private val logger = LoggerFactory.getLogger("gyst.server.Main")

fun main() {
    val port = System.getenv("SERVER_PORT")?.toIntOrNull() ?: 8080
    val dbUrl = System.getenv("DATABASE_URL") ?: "jdbc:postgresql://localhost:5432/gyst"
    val dbUser = System.getenv("DATABASE_USER") ?: "gyst"
    val dbPassword = System.getenv("DATABASE_PASSWORD") ?: "gyst"

    val dataSource = createDataSource(dbUrl, dbUser, dbPassword)
    migrateDatabase(dataSource)

    val authService = AuthService()
    logger.info("Starting GYST server on port {}", port)
    embeddedServer(Netty, port = port, host = "0.0.0.0") {
        gystModule(dataSource, authService)
    }.start(wait = true)
}

fun createDataSource(
    jdbcUrl: String,
    username: String,
    password: String,
): HikariDataSource = HikariDataSource(
    HikariConfig().apply {
        this.jdbcUrl = jdbcUrl
        this.username = username
        this.password = password
        maximumPoolSize = 10
    },
)

fun migrateDatabase(dataSource: javax.sql.DataSource) {
    Flyway
        .configure()
        .dataSource(dataSource)
        .locations("classpath:db/migrations")
        .load()
        .migrate()
}
