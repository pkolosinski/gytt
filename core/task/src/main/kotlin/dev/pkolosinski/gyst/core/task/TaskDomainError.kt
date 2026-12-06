package dev.pkolosinski.gyst.core.task

sealed interface TaskDomainError {
    data class NotFound(val id: TaskId) : TaskDomainError

    /** The Task changed since the version the caller last saw; nothing was written. */
    data class VersionMismatch(val id: TaskId) : TaskDomainError

    data class StorageUnavailable(val cause: Throwable? = null) : TaskDomainError

    data class Unexpected(val reason: String? = null) : TaskDomainError
}
