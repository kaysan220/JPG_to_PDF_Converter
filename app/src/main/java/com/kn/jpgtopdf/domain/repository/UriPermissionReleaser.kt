package com.kn.jpgtopdf.domain.repository

/**
 * Gives back the persistable read access taken for picker URIs (Galeri / File). Android limits
 * how many such grants an app may hold; releasing the unused ones keeps room for new imports.
 * No method throws: a grant that does not exist or a URI the provider does not own is ignored.
 */
interface UriPermissionReleaser {

    /** Releases the persistable read permission of every URI in [uris]. */
    suspend fun release(uris: List<String>)
}

/** A [UriPermissionReleaser] that releases nothing. For callers that never import picker URIs. */
object NoUriPermissionReleaser : UriPermissionReleaser {
    override suspend fun release(uris: List<String>) = Unit
}
