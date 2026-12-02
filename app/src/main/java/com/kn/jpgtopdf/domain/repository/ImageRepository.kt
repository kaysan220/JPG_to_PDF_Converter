package com.kn.jpgtopdf.domain.repository

import com.kn.jpgtopdf.domain.model.ImageItem

interface ImageRepository {
    /**
     * Reads metadata for each URI, in the same order as [uris].
     * Unreadable images are returned with `isValid = false` instead of throwing.
     */
    suspend fun loadMetadata(uris: List<String>, isTemp: Boolean): List<ImageItem>
}
