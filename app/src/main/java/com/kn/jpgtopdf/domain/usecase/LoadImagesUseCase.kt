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
}
