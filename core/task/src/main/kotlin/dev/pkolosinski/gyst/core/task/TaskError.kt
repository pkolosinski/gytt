package dev.pkolosinski.gyst.core.task

sealed interface TaskError {
    data class NotFound(val id: TaskId) : TaskError

    /** The Task changed since the version the caller last saw; nothing was written. */
    data class VersionMismatch(val id: TaskId) : TaskError

    data class StorageUnavailable(val cause: Throwable? = null) : TaskError

    data class Unexpected(val reason: String? = null) : TaskError
}
