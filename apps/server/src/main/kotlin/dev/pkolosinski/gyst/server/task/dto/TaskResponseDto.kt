@file:UseSerializers(InstantSerializer::class, LocalDateSerializer::class)

package dev.pkolosinski.gyst.server.task.dto

import dev.pkolosinski.gyst.server.shared.InstantSerializer
import dev.pkolosinski.gyst.server.shared.LocalDateSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import java.time.Instant
import java.time.LocalDate

@Serializable
data class TaskResponseDto(
    val id: String,
    val createdAt: Instant,
    val version: Long,
    val title: String,
    val description: String? = null,
    val status: TaskStatusDto,
    val steps: List<TaskStepDto>? = null,
    val startedOn: LocalDate,
    val completedOn: LocalDate? = null,
)
