package dev.pkolosinski.gyst.server.task.command

import dev.pkolosinski.gyst.core.task.TaskDomainError
import dev.pkolosinski.gyst.server.shared.HttpProblem
import dev.pkolosinski.gyst.server.shared.internalServerError

fun TaskDomainError.toHttpProblem() = when (this) {
    is TaskDomainError.NotFound -> HttpProblem(
        status = 404,
        title = "Task not found",
        detail = "Task with ID ${id.value} was not found.",
    )

    is TaskDomainError.VersionMismatch -> HttpProblem(
        status = 412,
        title = "Task version mismatch",
        detail = "Task with ID ${id.value} has changed since the version you last saw; " +
            "nothing was written.",
    )

    is TaskDomainError.StorageUnavailable -> HttpProblem(
        status = 503,
        title = "Storage unavailable",
        detail = cause?.message ?: "The storage system is currently unavailable.",
    )

    is TaskDomainError.Unexpected -> internalServerError(reason)
}
