package gyst.android.modules.ping

import androidx.compose.runtime.Composable
import com.powersync.PowerSyncDatabase
import com.powersync.db.schema.Column
import com.powersync.db.schema.Table

val PingTable: Table =
    Table(
        name = "pings",
        columns =
        listOf(
            Column.text("message"),
            Column.integer("updated_at"),
        ),
    )

@Composable
fun PingScreen(database: PowerSyncDatabase, connected: Boolean) {
    val repository = PingLocalRepository(database)
    PingContent(
        repository = repository,
        connected = connected,
    )
}
