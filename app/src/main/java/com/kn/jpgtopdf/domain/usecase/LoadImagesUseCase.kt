package com.kn.jpgtopdf.domain.usecase

import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.repository.ImageRepository
import java.util.UUID

/**
 * Reads metadata for picked/captured images and gives each one a unique session id.
 *
 * The result has the same order as [invoke]'s `uris`. Unreadable images are kept
 * with `isValid = false` (the repository never throws for a single bad image).
 *
 * @param newId id generator; replaceable in tests for deterministic ids.
 */
class LoadImagesUseCase(
    private val repository: ImageRepository,
    private val newId: () -> String = { UUID.randomUUID().toString() }
) {
    suspend operator fun invoke(uris: List<String>, isTemp: Boolean): List<ImageItem> {
        if (uris.isEmpty()) return emptyList()
        return repository.loadMetadata(uris, isTemp).map { it.copy(id = newId()) }
    }

    /**
     * For a session restored after process death: returns the ids of [items] that were valid
     * but can no longer be read (e.g. a temporary picker grant ended with the old process).
     * Items already invalid are not checked again.
     */
    suspend fun findUnreadable(items: List<ImageItem>): Set<String> {
        val toCheck = items.filter { it.isValid }
        if (toCheck.isEmpty()) return emptySet()
        val unreadableUris = repository.findUnreadable(toCheck.map { it.uri }.distinct())
        return toCheck.filter { it.uri in unreadableUris }.mapTo(HashSet()) { it.id }
    }
}
