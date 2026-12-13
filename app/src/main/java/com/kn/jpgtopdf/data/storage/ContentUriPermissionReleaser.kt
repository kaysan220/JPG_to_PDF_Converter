package com.kn.jpgtopdf.data.storage

import android.content.ContentResolver
import android.content.Intent
import androidx.core.net.toUri
import com.kn.jpgtopdf.core.DispatcherProvider
import com.kn.jpgtopdf.domain.repository.UriPermissionReleaser
import kotlinx.coroutines.withContext

/** Releases persistable read permissions through [ContentResolver.releasePersistableUriPermission]. */
class ContentUriPermissionReleaser(
    private val contentResolver: ContentResolver,
    private val dispatchers: DispatcherProvider
) : UriPermissionReleaser {

    override suspend fun release(uris: List<String>) {
        if (uris.isEmpty()) return
        withContext(dispatchers.io) {
            for (uri in uris) {
                try {
                    contentResolver.releasePersistableUriPermission(uri.toUri(), Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: SecurityException) {
                    // No such grant (e.g. the provider gave session-only access).
                } catch (_: IllegalArgumentException) {
                    // Not a URI of a provider that grants permissions.
                }
            }
        }
    }
}
