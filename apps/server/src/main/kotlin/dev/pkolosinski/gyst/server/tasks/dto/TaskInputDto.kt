package dev.pkolosinski.gyst.server.tasks.dto

import kotlinx.serialization.Serializable

@Serializable
data class TaskInputDto(
    val title: String,
    val description: String? = null,
    val status: TaskStatusDto,
    val steps: List<TaskStepDto>? = null,
    val startedOn: String,
    val completedOn: String? = null,
)
