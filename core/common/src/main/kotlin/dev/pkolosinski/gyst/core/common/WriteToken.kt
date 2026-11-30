package dev.pkolosinski.gyst.core.common

/** A value issued by a store to allow a conditional write against a snapshot. */
@JvmInline
value class WriteToken(val value: Long)
