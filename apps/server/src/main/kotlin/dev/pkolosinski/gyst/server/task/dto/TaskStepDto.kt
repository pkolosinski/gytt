package dev.pkolosinski.gyst.server.task.dto

import kotlinx.serialization.Serializable

@Serializable
data class TaskStepDto(val name: String, val completed: Boolean)
