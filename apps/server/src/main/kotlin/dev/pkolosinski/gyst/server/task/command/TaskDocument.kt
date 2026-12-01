@file:UseSerializers(InstantSerializer::class, LocalDateSerializer::class)

package dev.pkolosinski.gyst.server.task.command

import dev.pkolosinski.gyst.core.task.TaskStatus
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
    ;

    companion object {
        fun fromDomain(domain: TaskStatus): TaskStatusDocument =
            entries.first { it.domain == domain }
    }
}

@Serializable
internal data class TaskStepDocument(val name: String, val completed: Boolean)
