package dev.pkolosinski.gyst.core.task

import dev.pkolosinski.gyst.core.common.WriteToken

data class TaskSnapshot(val task: Task, val writeToken: WriteToken)
