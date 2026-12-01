package dev.pkolosinski.gyst.server.shared

import arrow.core.Either
import com.couchbase.client.core.error.CasMismatchException
import com.couchbase.client.core.error.DocumentExistsException
import com.couchbase.client.core.error.DocumentNotFoundException
import com.couchbase.client.kotlin.Collection
import dev.pkolosinski.gyst.core.common.DataAccessError

/** A stored document together with the CAS it was read at. */
data class StoredDocument<T>(val content: T, val cas: Long)

/**
 * Key-value operations on one collection, reporting Couchbase failures as [DataAccessError].
 * Content is bound through the cluster's JSON serializer.
 */
class CouchbaseClient(@PublishedApi internal val collection: Collection) {
    suspend inline fun <reified T> get(id: String): Either<DataAccessError, StoredDocument<T>> =
        Either.catch { collection.get(id) }
            .map { StoredDocument(it.contentAs<T>(), it.cas) }
            .mapLeft {
                when (it) {
                    is DocumentNotFoundException -> DataAccessError.NotFound
                    else -> DataAccessError.IOFailure(it)
                }
            }

    /** Returns [DataAccessError.Conflict] if a document with [id] already exists. */
    suspend inline fun <reified T> insert(id: String, content: T): Either<DataAccessError, Unit> =
        Either.catch { collection.insert(id, content) }
            .map { }
            .mapLeft {
                when (it) {
                    is DocumentExistsException -> DataAccessError.Conflict
                    else -> DataAccessError.IOFailure(it)
                }
            }

    /** Returns [DataAccessError.Conflict] if the stored CAS no longer equals [cas]. */
    suspend inline fun <reified T> replace(
        id: String,
        content: T,
        cas: Long,
    ): Either<DataAccessError, Unit> = Either.catch { collection.replace(id, content, cas = cas) }
        .map { }
        .mapLeft {
            when (it) {
                is DocumentNotFoundException -> DataAccessError.NotFound
                is CasMismatchException -> DataAccessError.Conflict
                else -> DataAccessError.IOFailure(it)
            }
        }
}
