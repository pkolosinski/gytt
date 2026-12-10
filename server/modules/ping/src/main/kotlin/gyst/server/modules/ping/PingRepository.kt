package gyst.server.modules.ping

import gyst.contract.PingDto
import gyst.contract.UpsertPingRequest
import javax.sql.DataSource

internal class PingRepository(
    private val dataSource: DataSource,
) {
    fun list(): List<PingDto> = dataSource.connection.use { conn ->
        conn
            .prepareStatement(
                "SELECT id, message, updated_at FROM pings ORDER BY updated_at DESC, id ASC",
            ).use { stmt ->
                stmt.executeQuery().use { rs ->
                    buildList {
                        while (rs.next()) {
                            add(
                                PingDto(
                                    id = rs.getString("id"),
                                    message = rs.getString("message"),
                                    updatedAt = rs.getLong("updated_at"),
                                ),
                            )
                        }
                    }
                }
            }
    }

    fun upsert(id: String, request: UpsertPingRequest): PingDto =
        dataSource.connection.use { conn ->
            conn
                .prepareStatement(
                    """
                    INSERT INTO pings (id, message, updated_at)
                    VALUES (?, ?, ?)
                    ON CONFLICT (id) DO UPDATE
                    SET message = EXCLUDED.message,
                        updated_at = EXCLUDED.updated_at
                    WHERE EXCLUDED.updated_at >= pings.updated_at
                    """.trimIndent(),
                ).use { stmt ->
                    stmt.setString(1, id)
                    stmt.setString(2, request.message)
                    stmt.setLong(3, request.updatedAt)
                    stmt.executeUpdate()
                }
            conn
                .prepareStatement("SELECT id, message, updated_at FROM pings WHERE id = ?")
                .use { stmt ->
                    stmt.setString(1, id)
                    stmt.executeQuery().use { rs ->
                        rs.next()
                        PingDto(
                            id = rs.getString("id"),
                            message = rs.getString("message"),
                            updatedAt = rs.getLong("updated_at"),
                        )
                    }
                }
        }

    fun delete(id: String) {
        dataSource.connection.use { conn ->
            conn.prepareStatement("DELETE FROM pings WHERE id = ?").use { stmt ->
                stmt.setString(1, id)
                stmt.executeUpdate()
            }
        }
    }
}
