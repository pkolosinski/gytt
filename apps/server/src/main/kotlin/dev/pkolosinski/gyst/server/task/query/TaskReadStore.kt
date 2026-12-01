package dev.pkolosinski.gyst.server.task.query

import arrow.core.Either
import com.couchbase.client.kotlin.Scope
import dev.pkolosinski.gyst.core.common.DataAccessError
import dev.pkolosinski.gyst.server.task.dto.TaskDto
import java.time.LocalDate

interface TaskReadStore {
    /** Active Tasks started on or before [to] and not completed before [from], oldest first. */
    suspend fun list(from: LocalDate, to: LocalDate): Either<DataAccessError, List<TaskDto>>
}

fun taskReadStore(couchbaseScope: Scope): TaskReadStore = CouchbaseTaskReadStore(couchbaseScope)
