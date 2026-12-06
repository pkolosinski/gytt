package dev.pkolosinski.gyst.core.task

import arrow.core.Either
import arrow.core.left
import dev.pkolosinski.gyst.core.common.DataAccessError

internal class TestTaskWriteStore(
    private val inMemoryStore: InMemoryTaskWriteStore,
) : TaskWriteStore by inMemoryStore {

    /** If true, all operations will fail with an IO error. */
    var ioFail = false

    /** Runs before each replace, to simulate a concurrent change. */
    var beforeWrite: suspend () -> Unit = {}

    fun cleanUp() {
        inMemoryStore.tasks.clear()
        beforeWrite = {}
        ioFail = false
    }

    /** The stored Task, archived or not; checks the effect of a command. */
    fun stored(id: TaskId): Task? = inMemoryStore.tasks[id]?.task

    fun storedCount(): Int = inMemoryStore.tasks.size

    override suspend fun findForUpdate(id: TaskId): Either<DataAccessError, TaskSnapshot> =
        runUnlessIOFail {
            inMemoryStore.findForUpdate(id)
        }

    override suspend fun insert(task: Task): Either<DataAccessError, Unit> = runUnlessIOFail {
        inMemoryStore.insert(task)
    }

    override suspend fun replace(
        expected: TaskSnapshot,
        updated: Task,
    ): Either<DataAccessError, Unit> {
        beforeWrite()
        return runUnlessIOFail {
            inMemoryStore.replace(expected, updated)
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
