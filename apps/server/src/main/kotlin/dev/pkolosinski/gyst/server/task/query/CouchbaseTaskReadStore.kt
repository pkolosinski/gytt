package dev.pkolosinski.gyst.server.task.query

import arrow.core.Either
import com.couchbase.client.kotlin.Scope
import com.couchbase.client.kotlin.query.QueryParameters
import com.couchbase.client.kotlin.query.QueryScanConsistency
import com.couchbase.client.kotlin.query.execute
import dev.pkolosinski.gyst.core.common.DataAccessError
import dev.pkolosinski.gyst.server.task.command.TASKS_COLLECTION
import dev.pkolosinski.gyst.server.task.dto.TaskDto
import java.time.LocalDate

internal class CouchbaseTaskReadStore(private val scope: Scope) : TaskReadStore {
    override suspend fun list(
        from: LocalDate,
        to: LocalDate,
    ): Either<DataAccessError, List<TaskDto>> = Either.catch {
        scope.query(
            "SELECT id, version, title, description, status, steps, startedOn, completedOn " +
                "FROM `$TASKS_COLLECTION`" +
                "WHERE status != \"archived\" AND startedOn <= \$to " +
                "AND (completedOn IS NOT VALUED OR completedOn >= \$from) " +
                "ORDER BY createdAt",
            parameters = QueryParameters.named {
                param("from", from.toString())
                param("to", to.toString())
            },
            consistency = QueryScanConsistency.requestPlus(),
        ).execute()
            .rows.map { it.contentAs<TaskDto>() }
    }.mapLeft { DataAccessError.IOFailure(it) }
}
