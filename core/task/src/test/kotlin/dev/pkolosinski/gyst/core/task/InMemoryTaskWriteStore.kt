package dev.pkolosinski.gyst.core.task

import arrow.core.Either
import arrow.core.left
import arrow.core.raise.either
import arrow.core.raise.ensure
import arrow.core.right
import dev.pkolosinski.gyst.core.common.DataAccessError
import dev.pkolosinski.gyst.core.common.WriteToken

class InMemoryTaskWriteStore : TaskWriteStore {
    private val tasks = mutableMapOf<TaskId, TaskSnapshot>()
    private var nextToken = 0L

    var ioFail = false

    /** Runs before each replace, to simulate a concurrent change. */
    var beforeWrite: suspend () -> Unit = {}

    fun cleanUp() {
        tasks.clear()
        beforeWrite = {}
        ioFail = false
    }

    /** The stored Task, archived or not; checks the effect of a command. */
    fun stored(id: TaskId): Task? = tasks[id]?.task

    fun storedCount(): Int = tasks.size

    override suspend fun findForUpdate(id: TaskId): Either<DataAccessError, TaskSnapshot> =
        runUnlessIOFail {
            tasks[id]?.right() ?: DataAccessError.NotFound.left()
        }

    override suspend fun insert(task: Task): Either<DataAccessError, Unit> = runUnlessIOFail {
        either {
            ensure(task.id !in tasks) { DataAccessError.Conflict }
            tasks[task.id] = TaskSnapshot(task, WriteToken(++nextToken))
        }
    }

    override suspend fun replace(
        expected: TaskSnapshot,
        updated: Task,
    ): Either<DataAccessError, Unit> {
        beforeWrite()
        return runUnlessIOFail {
            either {
                ensure(expected.task.id == updated.id) { DataAccessError.Conflict }
                ensure(updated.id in tasks) { DataAccessError.NotFound }

                val current = tasks.getValue(updated.id)

                ensure(current.writeToken == expected.writeToken) { DataAccessError.Conflict }
                tasks[updated.id] = TaskSnapshot(updated, WriteToken(++nextToken))
            }
        }
    }

    private suspend fun <T> runUnlessIOFail(
        block: suspend () -> Either<DataAccessError, T>,
    ): Either<DataAccessError, T> = if (ioFail) {
        DataAccessError.IOFailure(Exception()).left()
    } else {
        block()
    }
}
