package dev.pkolosinski.gyst.server.tasks.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class TaskStatusDto {
    @SerialName("todo")
    TODO,

    @SerialName("inProgress")
    IN_PROGRESS,

    @SerialName("completed")
    COMPLETED,
}
