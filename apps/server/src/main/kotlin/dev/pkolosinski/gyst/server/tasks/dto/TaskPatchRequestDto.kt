package dev.pkolosinski.gyst.server.tasks.dto

import kotlinx.serialization.Serializable

@Serializable
data class TaskPatchRequestDto(
    val title: String? = null,
    val description: String? = null,
    val status: TaskStatusDto? = null,
    val steps: List<TaskStepDto>? = null,
    val startedOn: String? = null,
    val completedOn: String? = null,
)
