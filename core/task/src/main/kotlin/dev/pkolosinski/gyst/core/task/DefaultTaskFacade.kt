package dev.pkolosinski.gyst.core.task

import arrow.core.Either
import arrow.core.raise.either
import arrow.core.raise.ensure
import arrow.core.right
import dev.pkolosinski.gyst.core.common.DataAccessError
import java.time.Instant

internal class DefaultTaskFacade(
    private val store: TaskWriteStore,
    private val newId: () -> TaskId,
) : TaskFacade {
    override suspend fun create(
        input: TaskDetails,
        createdAt: Instant,
    ): Either<TaskError, TaskCommandResult> = either {
        val newTask = Task(
            id = newId(),
            details = input,
            createdAt = createdAt,
            version = 1,
        )
        store.insert(newTask)
            .map { newTask.toCommandResult() }
            .mapLeft {
                when (it) {
                    is DataAccessError.IOFailure -> TaskError.StorageUnavailable(it.cause)
                    else -> TaskError.Unexpected("Unexpected error while creating task: $it")
                }
            }.bind()
    }

    override suspend fun update(
        id: TaskId,
        expectedVersion: Long,
        fields: TaskDetails,
    ): Either<TaskError, TaskCommandResult> = doUpdate(id, expectedVersion) { fields }

    override suspend fun patch(
        id: TaskId,
        expectedVersion: Long,
        patch: TaskPatch,
    ): Either<TaskError, TaskCommandResult> = if (patch.isEmpty()) {
        TaskCommandResult(id, expectedVersion).right()
    } else {
        doUpdate(id, expectedVersion) { it.apply(patch) }
    }

    override suspend fun archive(
        id: TaskId,
        expectedVersion: Long,
    ): Either<TaskError, TaskCommandResult> =
        doUpdate(id, expectedVersion) { it.copy(status = TaskStatus.ARCHIVED) }

    private suspend fun doUpdate(
        id: TaskId,
        expectedVersion: Long,
        fieldsUpdate: (TaskDetails) -> TaskDetails,
    ): Either<TaskError, TaskCommandResult> = either {
        val snapshot = findWritable(id, expectedVersion).bind()
        val existingTask = snapshot.task

        val updated = existingTask.nextVersion(newDetails = fieldsUpdate(existingTask.details))
        store.replace(snapshot, updated)
            .map { updated.toCommandResult() }
            .mapLeft { it.toTaskError(id) }
            .bind()
    }

    private suspend fun findWritable(
        id: TaskId,
        expectedVersion: Long,
    ): Either<TaskError, TaskSnapshot> = either {
        val snapshot = store.findForUpdate(id).mapLeft { it.toTaskError(id) }.bind()
        val existingTask = snapshot.task

        ensure(existingTask.details.status != TaskStatus.ARCHIVED) { TaskError.NotFound(id) }
        ensure(existingTask.version == expectedVersion) { TaskError.VersionMismatch(id) }

        snapshot
    }

    private fun Task.toCommandResult() = TaskCommandResult(id, version)

    private fun DataAccessError.toTaskError(id: TaskId): TaskError = when (this) {
        is DataAccessError.NotFound -> TaskError.NotFound(id)
        is DataAccessError.Conflict -> TaskError.VersionMismatch(id)
        is DataAccessError.IOFailure -> TaskError.StorageUnavailable(cause)
        else -> TaskError.Unexpected("Unexpected error while updating task: $this")
    }
}
