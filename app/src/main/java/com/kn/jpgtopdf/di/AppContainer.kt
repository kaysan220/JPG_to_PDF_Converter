package com.kn.jpgtopdf.di

import android.content.Context
import com.kn.jpgtopdf.core.DefaultDispatcherProvider
import com.kn.jpgtopdf.core.DispatcherProvider
import com.kn.jpgtopdf.data.image.BitmapDecoder
import com.kn.jpgtopdf.data.image.ImageMetadataReader
import com.kn.jpgtopdf.data.local.SettingsDataStore
import com.kn.jpgtopdf.data.pdf.PdfGenerator
import com.kn.jpgtopdf.data.pdf.PdfPreviewRenderer
import com.kn.jpgtopdf.data.repository.DraftRepositoryImpl
import com.kn.jpgtopdf.data.repository.ExportRepositoryImpl
import com.kn.jpgtopdf.data.repository.ImageRepositoryImpl
import com.kn.jpgtopdf.data.repository.PdfRepositoryImpl
import com.kn.jpgtopdf.data.repository.SettingsRepositoryImpl
import com.kn.jpgtopdf.data.storage.DocumentSaver
import com.kn.jpgtopdf.data.storage.ContentUriPermissionReleaser
import com.kn.jpgtopdf.data.storage.TempFileManager
import com.kn.jpgtopdf.data.storage.ZipWriter
import com.kn.jpgtopdf.domain.repository.DraftRepository
import com.kn.jpgtopdf.domain.repository.ExportRepository
import com.kn.jpgtopdf.domain.repository.ImageRepository
import com.kn.jpgtopdf.domain.repository.PdfRepository
import com.kn.jpgtopdf.domain.repository.SettingsRepository
import com.kn.jpgtopdf.domain.repository.TempFileRepository
import com.kn.jpgtopdf.domain.repository.UriPermissionReleaser
import com.kn.jpgtopdf.domain.usecase.CalculatePageLayoutUseCase
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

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

    private val startupCleanupClaimed = AtomicBoolean(false)

    /**
     * True for the first caller in this process, false afterwards. The first `SessionViewModel`
     * uses it to delete leftover cache files from earlier processes; a ViewModel created later
     * (e.g. by a second MainActivity) must not, because its files belong to the running session.
     */
    fun claimStartupCleanup(): Boolean = startupCleanupClaimed.compareAndSet(false, true)

    val imageRepository: ImageRepository by lazy {
        ImageRepositoryImpl(
            metadataReader = ImageMetadataReader(appContext.contentResolver),
            dispatchers = dispatchers
        )
    }

    // One instance shared by the temp-file contract and the PDF repository.
    private val tempFileManager: TempFileManager by lazy {
        TempFileManager(appContext, dispatchers)
    }

    val tempFileRepository: TempFileRepository get() = tempFileManager

    val pdfRepository: PdfRepository by lazy {
        PdfRepositoryImpl(
            pdfGenerator = PdfGenerator(
                bitmapDecoder = BitmapDecoder(appContext.contentResolver),
                calculatePageLayout = CalculatePageLayoutUseCase()
            ),
            // One instance: its lock serializes every access to the preview file.
            previewRenderer = PdfPreviewRenderer(),
            tempFileManager = tempFileManager,
            dispatchers = dispatchers
        )
    }

    val exportRepository: ExportRepository by lazy {
        ExportRepositoryImpl(
            tempFileManager = tempFileManager,
            zipWriter = ZipWriter(),
            documentSaver = DocumentSaver(appContext),
            dispatchers = dispatchers
        )
    }

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepositoryImpl(SettingsDataStore(appContext))
    }

    val uriPermissionReleaser: UriPermissionReleaser by lazy {
        ContentUriPermissionReleaser(appContext.contentResolver, dispatchers)
    }

    // filesDir/draft/draft.json; its photos are in filesDir/draft/photos (TempFileManager).
    val draftRepository: DraftRepository by lazy {
        DraftRepositoryImpl(File(appContext.filesDir, "draft"), dispatchers)
    }
}
