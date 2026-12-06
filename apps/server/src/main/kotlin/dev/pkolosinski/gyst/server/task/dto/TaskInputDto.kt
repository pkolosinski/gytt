@file:UseSerializers(LocalDateSerializer::class)

package dev.pkolosinski.gyst.server.task.dto

import dev.pkolosinski.gyst.core.task.TaskDetails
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
) {
    fun toDomain() = TaskDetails(
        title = title,
        description = description,
        status = status.toDomain(),
        steps = steps.orEmpty().map { it.toDomain() },
        startedOn = startedOn,
        completedOn = completedOn,
    )
}
