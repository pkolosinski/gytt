package dev.pkolosinski.gyst.server.task.dto

import dev.pkolosinski.gyst.core.task.TaskStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class TaskStatusDto(private val domain: TaskStatus) {
    @SerialName("todo")
    TODO(TaskStatus.TODO),

    @SerialName("inProgress")
    IN_PROGRESS(TaskStatus.IN_PROGRESS),

    @SerialName("completed")
    COMPLETED(TaskStatus.COMPLETED),
    ;

    fun toDomain() = domain
}
