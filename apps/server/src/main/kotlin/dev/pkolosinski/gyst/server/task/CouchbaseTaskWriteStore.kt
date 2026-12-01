package dev.pkolosinski.gyst.server.task

import arrow.core.Either
import dev.pkolosinski.gyst.core.common.DataAccessError
import dev.pkolosinski.gyst.core.common.WriteToken
import dev.pkolosinski.gyst.core.task.Task
import dev.pkolosinski.gyst.core.task.TaskId
import dev.pkolosinski.gyst.core.task.TaskSnapshot
import dev.pkolosinski.gyst.core.task.TaskWriteStore
import dev.pkolosinski.gyst.server.shared.CouchbaseClient

internal class CouchbaseTaskWriteStore(
    private val couchbaseClient: CouchbaseClient,
) : TaskWriteStore {
    override suspend fun findForUpdate(id: TaskId): Either<DataAccessError, TaskSnapshot> =
        couchbaseClient.get<TaskDocument>(id.value)
            .map { TaskSnapshot(it.content.toTask(), WriteToken(it.cas)) }

    override suspend fun insert(task: Task): Either<DataAccessError, Unit> =
        couchbaseClient.insert(task.id.value, task.toDocument())

    override suspend fun replace(
        expected: TaskSnapshot,
        updated: Task,
    ): Either<DataAccessError, Unit> =
        couchbaseClient.replace(updated.id.value, updated.toDocument(), expected.writeToken.value)
}
