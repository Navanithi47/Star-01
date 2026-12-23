package com.example.clutterx.media

import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract
import com.example.clutterx.domain.classification.ClassificationThresholds
import com.example.clutterx.domain.classification.MediaCategoryClassifier
import com.example.clutterx.domain.model.MediaItem
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.util.ArrayDeque
import kotlin.math.abs

/**
 * Scans only folders explicitly granted by the user via Android's Storage Access Framework
 * (`ACTION_OPEN_DOCUMENT_TREE`). Never bypasses Android restrictions or accesses private app data.
 */
class SafFolderScanner(
    private val contentResolver: ContentResolver
) {
    suspend fun scanGrantedTrees(
        treeUriStrings: Set<String>,
        nowEpochSeconds: Long,
        thresholds: ClassificationThresholds
    ): List<MediaItem> {
        if (treeUriStrings.isEmpty()) return emptyList()

        val collected = mutableListOf<MediaItem>()
        val jobContext = currentCoroutineContext()

        for (treeString in treeUriStrings) {
            jobContext.ensureActive()
            val treeUri = runCatching { Uri.parse(treeString) }.getOrNull() ?: continue
            val rootDocId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()
                ?: continue

            val queue = ArrayDeque<String>()
            queue.add(rootDocId)
            var visitedDirs = 0

            while (queue.isNotEmpty() && visitedDirs < MAX_DIRS_PER_TREE) {
                jobContext.ensureActive()
                val parentDocId = queue.removeFirst()
                visitedDirs++

                val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
                val projection = arrayOf(
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    DocumentsContract.Document.COLUMN_MIME_TYPE,
                    DocumentsContract.Document.COLUMN_SIZE,
                    DocumentsContract.Document.COLUMN_LAST_MODIFIED
                )

                runCatching {
                    contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                        val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                        val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                        val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                        val sizeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
                        val modIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)

                        while (cursor.moveToNext()) {
                            jobContext.ensureActive()
                            val docId = if (idIdx >= 0 && !cursor.isNull(idIdx)) cursor.getString(idIdx) else continue
                            val name = if (nameIdx >= 0 && !cursor.isNull(nameIdx)) cursor.getString(nameIdx) else "Document"
                            if (name.startsWith('.')) continue

                            val mime = if (mimeIdx >= 0 && !cursor.isNull(mimeIdx)) cursor.getString(mimeIdx) else ""
                            if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                                queue.add(docId)
                                continue
                            }

                            if (!mime.startsWith("image/") && !mime.startsWith("video/")) continue
                            val size = if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) cursor.getLong(sizeIdx) else 0L
                            if (size <= 0L) continue

                            val modMillis = if (modIdx >= 0 && !cursor.isNull(modIdx)) cursor.getLong(modIdx) else 0L
                            val modSec = if (modMillis > 0L) modMillis / 1000L else 0L
                            val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                            val stableId = -abs(docUri.toString().hashCode().toLong()).coerceAtLeast(1L)

                            val base = MediaItem(
                                id = stableId,
                                contentUri = docUri.toString(),
                                displayName = name,
                                mimeType = mime,
                                sizeBytes = size,
                                dateAddedEpochSeconds = modSec,
                                dateModifiedEpochSeconds = modSec,
                                relativePath = "Selected Folder/",
                                bucketName = treeUri.lastPathSegment ?: "Selected Folder"
                            )
                            val categories = MediaCategoryClassifier.classify(
                                item = base,
                                nowEpochSeconds = nowEpochSeconds,
                                thresholds = thresholds
                            )
                            collected.add(base.copy(categories = categories))
                        }
                    }
                }
            }
        }
        return collected
    }

    companion object {
        private const val MAX_DIRS_PER_TREE = 100
    }
}
