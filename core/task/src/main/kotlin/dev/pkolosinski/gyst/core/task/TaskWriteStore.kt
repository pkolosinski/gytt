package dev.pkolosinski.gyst.core.task

import arrow.core.Either
import dev.pkolosinski.gyst.core.common.DataAccessError

/** The write side of Task storage: what commands need to change a Task safely. */
interface TaskWriteStore {
    /** Includes archived Tasks. Returns [DataAccessError.NotFound] when the record is missing. */
    suspend fun findForUpdate(id: TaskId): Either<DataAccessError, TaskSnapshot>

    /** Returns [DataAccessError.Conflict] if a Task with this ID already exists. */
    suspend fun insert(task: Task): Either<DataAccessError, Unit>

    /**
     * Replaces the Task with the same ID as [expected] only if its write token still matches.
     * Returns [DataAccessError.Conflict] if it changed, or [DataAccessError.NotFound] if missing.
     */
    suspend fun replace(expected: TaskSnapshot, updated: Task): Either<DataAccessError, Unit>
}

fun inMemoryTaskWriteStore(): TaskWriteStore = InMemoryTaskWriteStore()
