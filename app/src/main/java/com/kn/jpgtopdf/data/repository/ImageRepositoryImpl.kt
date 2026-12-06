package com.kn.jpgtopdf.data.repository

import androidx.core.net.toUri
import com.kn.jpgtopdf.core.DispatcherProvider
import com.kn.jpgtopdf.data.image.ImageMetadataReader
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.repository.ImageRepository
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

class ImageRepositoryImpl(
    private val metadataReader: ImageMetadataReader,
    private val dispatchers: DispatcherProvider
) : ImageRepository {

    /** Items keep the input order and have an empty id (assigned by LoadImagesUseCase). */
    override suspend fun loadMetadata(uris: List<String>, isTemp: Boolean): List<ImageItem> =
        withContext(dispatchers.io) {
            uris.map { uri ->
                ensureActive()
                metadataReader.read(uri.toUri(), isTemp)
            }
        }

    override suspend fun findUnreadable(uris: List<String>): Set<String> =
        withContext(dispatchers.io) {
            uris.filterTo(HashSet()) { uri ->
                ensureActive()
                !metadataReader.canRead(uri.toUri())
            }
        }
}
