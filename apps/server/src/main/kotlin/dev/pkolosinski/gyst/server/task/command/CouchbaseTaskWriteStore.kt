package dev.pkolosinski.gyst.server.task.command

import arrow.core.Either
import dev.pkolosinski.gyst.core.common.DataAccessError
import dev.pkolosinski.gyst.core.common.WriteToken
import dev.pkolosinski.gyst.core.task.Task
import dev.pkolosinski.gyst.core.task.TaskDetails
import dev.pkolosinski.gyst.core.task.TaskId
import dev.pkolosinski.gyst.core.task.TaskSnapshot
import dev.pkolosinski.gyst.core.task.TaskStep
import dev.pkolosinski.gyst.core.task.TaskWriteStore
import dev.pkolosinski.gyst.server.shared.CouchbaseClient

internal class CouchbaseTaskWriteStore(
    private val couchbaseClient: CouchbaseClient,
) : TaskWriteStore {
    override suspend fun findForUpdate(id: TaskId): Either<DataAccessError, TaskSnapshot> =
        couchbaseClient.get<TaskDocument>(id.value)
            .map { TaskSnapshot(it.content.toTask(), WriteToken(it.cas)) }

    override suspend fun insert(task: Task): Either<DataAccessError, Unit> = couchbaseClient.insert(
        id = task.id.value,
        content = task.toDocument(),
    )

    override suspend fun replace(
        expected: TaskSnapshot,
        updated: Task,
    ): Either<DataAccessError, Unit> = couchbaseClient.replace(
        id = updated.id.value,
        content = updated.toDocument(),
        cas = expected.writeToken.value,
    )
}

private fun Task.toDocument() = TaskDocument(
    id = id.value,
    createdAt = createdAt,
    version = version,
    title = details.title,
    description = details.description,
    status = TaskStatusDocument.fromDomain(details.status),
    steps = details.steps.map { TaskStepDocument(it.text, it.completed) }.ifEmpty { null },
    startedOn = details.startedOn,
    completedOn = details.completedOn,
)

private fun TaskDocument.toTask() = Task(
    id = TaskId(id),
    createdAt = createdAt,
    version = version,
    details = TaskDetails(
        title = title,
        description = description,
        status = status.domain,
        steps = steps.orEmpty().map { TaskStep(it.name, it.completed) },
        startedOn = startedOn,
        completedOn = completedOn,
    ),
)
