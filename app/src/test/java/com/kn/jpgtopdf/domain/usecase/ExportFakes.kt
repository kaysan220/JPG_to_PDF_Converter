package com.kn.jpgtopdf.domain.usecase

import com.kn.jpgtopdf.domain.model.ExportError
import com.kn.jpgtopdf.domain.model.ExportResult
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.PdfSettings
import com.kn.jpgtopdf.domain.repository.ExportRepository
import com.kn.jpgtopdf.domain.repository.PdfOutput
import com.kn.jpgtopdf.domain.repository.PdfRepository
import com.kn.jpgtopdf.domain.repository.PreviewPage
import kotlinx.coroutines.delay

/** Fake `cache/export/`: [files] holds the names currently "on disk". */
class FakeExportRepository : ExportRepository {
    val files = mutableSetOf<String>()
    var clearCount = 0
    var failZip = false
    val zipCalls = mutableListOf<Pair<String, List<String>>>()

    override suspend fun clear() {
        clearCount++
        files.clear()
    }

    override suspend fun delete(fileNames: List<String>) {
        files.removeAll(fileNames.toSet())
    }

    override suspend fun zip(zipFileName: String, entryFileNames: List<String>): ExportResult {
        zipCalls += zipFileName to entryFileNames
        if (failZip) return ExportResult.Failure(ExportError.WRITE_FAILED, "zip failed")
        files += zipFileName
        return ExportResult.Success(listOf("/cache/export/$zipFileName"), 0, ZIP_BYTES)
    }

    /** (fileName, targetUri) of every copy request. */
    val copyCalls = mutableListOf<Pair<String, String>>()
    var failCopy = false

    /** Virtual time a copy takes. */
    var copyMillis = 0L

    override suspend fun copyToDocument(fileName: String, targetUri: String): Boolean {
        copyCalls += fileName to targetUri
        if (copyMillis > 0) delay(copyMillis)
        return !failCopy && fileName in files
    }

    /** (fileName, treeUri, mimeType) of every folder copy request. */
    val folderCalls = mutableListOf<Triple<String, String, String>>()

    /** File names whose folder copy fails. */
    val failFolderFiles = mutableSetOf<String>()

    override suspend fun copyToFolder(fileName: String, treeUri: String, mimeType: String): Boolean {
        folderCalls += Triple(fileName, treeUri, mimeType)
        if (copyMillis > 0) delay(copyMillis)
        return fileName !in failFolderFiles && fileName in files
    }

    companion object {
        const val ZIP_BYTES = 500L
    }
}

/**
 * Fake engine: one page per valid image, [BYTES_PER_PAGE] bytes per page. The file appears on
 * "disk" when generation starts and is **never** removed by the fake, so a test can prove that the
 * use case cleans up after a failure or cancel.
 */
class FakeExportPdfRepository(private val disk: FakeExportRepository) : PdfRepository {
    class Call(
        val imageIds: List<String>,
        val maxDpi: Int,
        val jpegQuality: Int,
        val forceOnePerPage: Boolean,
        val fileName: String
    )

    val calls = mutableListOf<Call>()

    /** Virtual time spent per page. */
    var millisPerPage = 0L

    /** 1-based number of the call that fails, or 0 for none. */
    var failOnCall = 0
    var failure = ExportResult.Failure(ExportError.IMAGE_UNREADABLE, "broken.jpg")

    override suspend fun generate(
        images: List<ImageItem>,
        settings: PdfSettings,
        maxDpi: Int,
        jpegQuality: Int,
        forceOnePerPage: Boolean,
        output: PdfOutput,
        onProgress: (page: Int, total: Int) -> Unit
    ): ExportResult {
        val name = (output as PdfOutput.Export).fileName
        calls += Call(images.filter { it.isValid }.map { it.id }, maxDpi, jpegQuality, forceOnePerPage, name)
        disk.files += name
        val pages = images.count { it.isValid }
        for (page in 1..pages) {
            if (millisPerPage > 0) delay(millisPerPage)
            onProgress(page, pages)
        }
        if (calls.size == failOnCall) return failure
        return ExportResult.Success(listOf("/cache/export/$name"), pages, pages * BYTES_PER_PAGE)
    }

    override suspend fun renderPreviewPage(pageIndex: Int, maxWidthPx: Int, maxHeightPx: Int): PreviewPage? = null

    companion object {
        const val BYTES_PER_PAGE = 1000L
    }
}
