package com.kn.jpgtopdf.domain.repository

import com.kn.jpgtopdf.domain.model.Draft

/**
 * Persistent storage of the single [Draft]. No method throws; failures are reported through
 * the return value.
 */
interface DraftRepository {

    /** The saved draft, or null if there is none or it cannot be read (missing, corrupt, unknown version). */
    suspend fun load(): Draft?

    /** Replaces the saved draft with [draft]. Returns false if it could not be written; the old draft is then kept. */
    suspend fun save(draft: Draft): Boolean

    /** Deletes the saved draft's data file. */
    suspend fun clear()
}

/** A [DraftRepository] that keeps nothing. For callers that never use drafts. */
object NoDraftRepository : DraftRepository {
    override suspend fun load(): Draft? = null
    override suspend fun save(draft: Draft): Boolean = false
    override suspend fun clear() = Unit
}
