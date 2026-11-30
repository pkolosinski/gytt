package dev.pkolosinski.gyst.core.common

sealed interface DataAccessError {
    data object NotFound : DataAccessError

    /** A write precondition failed, such as a stale write token or an existing key on insert. */
    data object Conflict : DataAccessError

    data class IOFailure(val cause: Throwable) : DataAccessError
}
