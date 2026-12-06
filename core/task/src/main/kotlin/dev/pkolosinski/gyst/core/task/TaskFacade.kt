package dev.pkolosinski.gyst.core.task

import arrow.core.Either
import java.time.Instant

interface TaskFacade {
    suspend fun create(
        input: TaskDetails,
        createdAt: Instant,
    ): Either<TaskDomainError, TaskCommandResult>

    suspend fun update(
        id: TaskId,
        expectedVersion: Long,
        fields: TaskDetails,
    ): Either<TaskDomainError, TaskCommandResult>

    suspend fun patch(
        id: TaskId,
        expectedVersion: Long,
        patch: TaskPatch,
    ): Either<TaskDomainError, TaskCommandResult>

    suspend fun archive(
        id: TaskId,
        expectedVersion: Long,
    ): Either<TaskDomainError, TaskCommandResult>
}

fun taskFacade(store: TaskWriteStore, idGenerator: () -> TaskId): TaskFacade =
    DefaultTaskFacade(store, idGenerator)
