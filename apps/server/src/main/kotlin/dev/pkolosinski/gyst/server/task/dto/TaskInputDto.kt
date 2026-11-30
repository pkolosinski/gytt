@file:UseSerializers(LocalDateSerializer::class)

package dev.pkolosinski.gyst.server.task.dto

import dev.pkolosinski.gyst.server.shared.LocalDateSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import java.time.LocalDate

@Serializable
data class TaskInputDto(
    val title: String,
    val description: String? = null,
    val status: TaskStatusDto,
    val steps: List<TaskStepDto>? = null,
    val startedOn: LocalDate,
    val completedOn: LocalDate? = null,
)
