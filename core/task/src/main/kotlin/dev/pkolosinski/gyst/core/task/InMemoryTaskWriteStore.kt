package dev.pkolosinski.gyst.core.task

import arrow.core.Either
import arrow.core.left
import arrow.core.raise.either
import arrow.core.raise.ensure
import arrow.core.right
import dev.pkolosinski.gyst.core.common.DataAccessError
import dev.pkolosinski.gyst.core.common.WriteToken

internal class InMemoryTaskWriteStore : TaskWriteStore {
    private var nextToken = 0L
    internal val tasks = mutableMapOf<TaskId, TaskSnapshot>()

    override suspend fun findForUpdate(id: TaskId): Either<DataAccessError, TaskSnapshot> =
        tasks[id]?.right() ?: DataAccessError.NotFound.left()

    override suspend fun insert(task: Task): Either<DataAccessError, Unit> = either {
        ensure(task.id !in tasks) { DataAccessError.Conflict }
        tasks[task.id] = TaskSnapshot(task, WriteToken(++nextToken))
    }

    override suspend fun replace(
        expected: TaskSnapshot,
        updated: Task,
    ): Either<DataAccessError, Unit> = either {
        ensure(expected.task.id == updated.id) { DataAccessError.Conflict }
        ensure(updated.id in tasks) { DataAccessError.NotFound }

        val current = tasks.getValue(updated.id)

        ensure(current.writeToken == expected.writeToken) { DataAccessError.Conflict }
        tasks[updated.id] = TaskSnapshot(updated, WriteToken(++nextToken))
    }
}
