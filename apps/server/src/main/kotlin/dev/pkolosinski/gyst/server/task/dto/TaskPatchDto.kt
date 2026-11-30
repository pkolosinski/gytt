@file:UseSerializers(LocalDateSerializer::class)

package dev.pkolosinski.gyst.server.task.dto

import dev.pkolosinski.gyst.server.shared.LocalDateSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import java.time.LocalDate

@Serializable
data class TaskPatchDto(
    val title: String? = null,
    val description: String? = null,
    val status: TaskStatusDto? = null,
    val steps: List<TaskStepDto>? = null,
    val startedOn: LocalDate? = null,
    val completedOn: LocalDate? = null,
)
