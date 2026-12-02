package com.kn.jpgtopdf.di

import android.content.Context
import com.kn.jpgtopdf.core.DefaultDispatcherProvider
import com.kn.jpgtopdf.core.DispatcherProvider
import com.kn.jpgtopdf.data.image.ImageMetadataReader
import com.kn.jpgtopdf.data.repository.ImageRepositoryImpl
import com.kn.jpgtopdf.data.storage.TempFileManager
import com.kn.jpgtopdf.domain.repository.ImageRepository
import com.kn.jpgtopdf.domain.repository.TempFileRepository

/**
 * Manual dependency container (no Hilt, see DECISIONS D19). One instance per process,
 * owned by [com.kn.jpgtopdf.JpgToPdfApp].
 *
 * Repositories and use cases are wired here as they are added.
 */
class AppContainer(context: Context) {

    // Only the application context is kept, never an Activity context.
    private val appContext: Context = context.applicationContext

    val dispatchers: DispatcherProvider = DefaultDispatcherProvider

    val imageRepository: ImageRepository by lazy {
        ImageRepositoryImpl(
            metadataReader = ImageMetadataReader(appContext.contentResolver),
            dispatchers = dispatchers
        )
    }

    val tempFileRepository: TempFileRepository by lazy {
        TempFileManager(appContext, dispatchers)
    }
}
