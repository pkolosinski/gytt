package dev.pkolosinski.gyst.core.task

/** The identity and version a command wrote. */
data class TaskCommandResult(val id: TaskId, val version: Long)
