package gyst.android.modules.ping

import com.powersync.PowerSyncDatabase
import gyst.contract.PingDto
import kotlinx.coroutines.flow.Flow
import java.util.UUID

internal class PingLocalRepository(
    private val database: PowerSyncDatabase,
) {
    fun watchAll(): Flow<List<PingDto>> = database.watch(
        "SELECT id, message, updated_at FROM pings ORDER BY updated_at DESC, id ASC",
    ) { cursor ->
        PingDto(
            id = cursor.getString(0) ?: "",
            message = cursor.getString(1) ?: "",
            updatedAt = cursor.getLong(2) ?: 0L,
        )
    }

    suspend fun create(message: String) {
        val trimmed = message.trim()
        if (trimmed.isEmpty()) return
        val id = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        database.execute(
            sql = "INSERT INTO pings (id, message, updated_at) VALUES (?, ?, ?)",
            parameters = listOf(id, trimmed, now),
        )
    }

    suspend fun delete(id: String) {
        database.execute(
            sql = "DELETE FROM pings WHERE id = ?",
            parameters = listOf(id),
        )
    }
}
