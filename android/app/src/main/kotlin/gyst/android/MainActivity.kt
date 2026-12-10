package gyst.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.powersync.DatabaseDriverFactory
import com.powersync.PowerSyncDatabase
import com.powersync.db.schema.Schema
import gyst.android.modules.ping.PingScreen
import gyst.android.modules.ping.PingTable

class MainActivity : ComponentActivity() {
    private lateinit var database: PowerSyncDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        database =
            PowerSyncDatabase(
                factory = DatabaseDriverFactory(applicationContext),
                schema = Schema(listOf(PingTable)),
                dbFilename = "gyst.db",
            )
        val syncClient = GystSyncClient(BuildConfig.SERVER_URL)

        setContent {
            val status by database.currentStatus.asFlow().collectAsState(
                initial = database.currentStatus,
            )

            LaunchedEffect(Unit) {
                database.connect(
                    endpoint = BuildConfig.POWERSYNC_URL,
                    authenticator = syncClient,
                    uploader = { syncClient.uploadData(it) },
                )
            }

            MaterialTheme {
                Surface {
                    PingScreen(
                        database = database,
                        connected = status.connected,
                    )
                }
            }
        }
    }
}
