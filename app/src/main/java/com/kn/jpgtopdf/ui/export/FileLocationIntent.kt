package com.kn.jpgtopdf.ui.export

import android.content.Intent
import android.net.Uri
import com.kn.jpgtopdf.domain.model.PublicPathFormatter
import java.net.URLEncoder

/**
 * The intent that opens an export folder in a file manager (**Buka lokasi file**). The document id
 * and URI are built without Android classes, so they can be unit-tested.
 */
object FileLocationIntent {

    private const val AUTHORITY = "com.android.externalstorage.documents"

    // DocumentsContract.Document.MIME_TYPE_DIR
    private const val MIME_DIRECTORY = "vnd.android.document/directory"

    /**
     * Document id of `Documents/JPG to PDF` on the primary storage, or of [subfolder] inside it
     * (one PDF per image, folder mode). Single files and ZIPs are in the root folder.
     */
    fun documentId(subfolder: String?): String {
        val root = "primary:" + PublicPathFormatter.RELATIVE_ROOT.trimEnd('/')
        return if (subfolder == null) root else "$root/$subfolder"
    }

    /** Document URI of that folder; `:`, `/` and spaces of the id are percent-encoded. */
    fun uriString(subfolder: String?): String {
        // URLEncoder writes a space as "+", which a URI path would keep as a plus sign.
        val id = URLEncoder.encode(documentId(subfolder), "UTF-8").replace("+", "%20")
        return "content://$AUTHORITY/document/$id"
    }

    /**
     * No URI permission flag: this app holds none for that provider, and asking to grant one
     * would throw a SecurityException.
     */
    fun create(subfolder: String?): Intent =
        Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse(uriString(subfolder)), MIME_DIRECTORY)
}
