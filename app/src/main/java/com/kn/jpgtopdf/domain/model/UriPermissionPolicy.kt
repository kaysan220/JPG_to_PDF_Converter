package com.kn.jpgtopdf.domain.model

/**
 * Decides which picker URIs may have their persistable permission released.
 *
 * Only images with `isTempFile == false` have such a permission (they point to the user's
 * Galeri/File). Temp files are FileProvider URIs of this app and are never touched.
 * A URI is still in use while the current session **or** the saved draft lists it: the draft
 * keeps its URIs in `draft.json`, so a photo removed from the session but still in the draft
 * must keep its access until the draft is replaced or deleted.
 */
object UriPermissionPolicy {

    /** Picker URIs listed by the session images or the draft images. */
    fun inUse(session: List<ImageItem>, draft: List<ImageItem>): Set<String> {
        val uris = HashSet<String>()
        for (image in session) if (!image.isTempFile) uris += image.uri
        for (image in draft) if (!image.isTempFile) uris += image.uri
        return uris
    }

    /**
     * Picker URIs among [candidates] (each once, in order) that are not in [inUse]. Temp files
     * are never returned.
     */
    fun releasable(candidates: List<ImageItem>, inUse: Set<String>): List<String> =
        candidates.asSequence()
            .filter { !it.isTempFile }
            .map { it.uri }
            .filter { it !in inUse }
            .distinct()
            .toList()
}
