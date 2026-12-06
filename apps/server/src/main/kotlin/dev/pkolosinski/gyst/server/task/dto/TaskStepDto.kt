package dev.pkolosinski.gyst.server.task.dto

import dev.pkolosinski.gyst.core.task.TaskStep
import kotlinx.serialization.Serializable

@Serializable
data class TaskStepDto(val name: String, val completed: Boolean) {
    fun toDomain() = TaskStep(name, completed)
}
