package dev.pkolosinski.gyst.core.task

import arrow.core.None
import arrow.core.Option
import java.time.LocalDate

/**
 * A partial update: `arrow.core.None` leaves a part unchanged. An empty patch is ignored: nothing is
 * written and the version stays the same.
 */
data class TaskPatch(
    val title: Option<String> = None,
    val description: Option<String?> = None,
    val status: Option<TaskStatus> = None,
    val steps: Option<List<TaskStep>> = None,
    val startedOn: Option<LocalDate> = None,
    val completedOn: Option<LocalDate?> = None,
) {
    fun isEmpty(): Boolean = this == TaskPatch()
}
