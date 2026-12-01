@file:UseSerializers(InstantSerializer::class, LocalDateSerializer::class)

package dev.pkolosinski.gyst.server.task

import dev.pkolosinski.gyst.core.task.Task
import dev.pkolosinski.gyst.core.task.TaskDetails
import dev.pkolosinski.gyst.core.task.TaskId
import dev.pkolosinski.gyst.core.task.TaskStatus
import dev.pkolosinski.gyst.core.task.TaskStep
import dev.pkolosinski.gyst.server.shared.InstantSerializer
import dev.pkolosinski.gyst.server.shared.LocalDateSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import java.time.Instant
import java.time.LocalDate

internal const val TASKS_COLLECTION = "tasks"

/**
 * The stored shape of a Task, keyed by its id in the `tasks` collection. It is the seam between
 * the command adapter and the query slices.
 */
@Serializable
internal data class TaskDocument(
    val id: String,
    val createdAt: Instant,
    val version: Long,
    val title: String,
    val description: String? = null,
    val status: TaskStatusDocument,
    val steps: List<TaskStepDocument>? = null,
    val startedOn: LocalDate,
    val completedOn: LocalDate? = null,
)

@Serializable
internal enum class TaskStatusDocument(val domain: TaskStatus) {
    @SerialName("todo")
    TODO(TaskStatus.TODO),

    @SerialName("inProgress")
    IN_PROGRESS(TaskStatus.IN_PROGRESS),

    @SerialName("completed")
    COMPLETED(TaskStatus.COMPLETED),

    @SerialName("archived")
    ARCHIVED(TaskStatus.ARCHIVED),
}

@Serializable
internal data class TaskStepDocument(val name: String, val completed: Boolean)

internal fun Task.toDocument() = TaskDocument(
    id = id.value,
    createdAt = createdAt,
    version = version,
    title = details.title,
    description = details.description,
    status = TaskStatusDocument.entries.first { it.domain == details.status },
    steps = details.steps.map { TaskStepDocument(it.text, it.completed) }.ifEmpty { null },
    startedOn = details.startedOn,
    completedOn = details.completedOn,
)

internal fun TaskDocument.toTask() = Task(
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
