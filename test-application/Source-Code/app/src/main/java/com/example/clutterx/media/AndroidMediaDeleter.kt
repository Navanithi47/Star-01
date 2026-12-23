package com.example.clutterx.media

import android.app.PendingIntent
import android.content.ContentResolver
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.provider.MediaStore
import com.example.clutterx.domain.model.MediaItem
import com.example.clutterx.domain.usecase.DeletionOutcome
import com.example.clutterx.domain.usecase.MediaDeletionGateway
import com.example.clutterx.util.DefaultDispatcherProvider
import com.example.clutterx.util.DispatcherProvider
import kotlinx.coroutines.withContext

/**
 * Android [ContentResolver] implementation of [MediaDeletionGateway].
 * Uses [MediaStore.createDeleteRequest] on Android 11+ so the system confirmation sheet is
 * always shown for MediaStore items, and [DocumentsContract.deleteDocument] for user-approved SAF files.
 */
class AndroidMediaDeleter(
    private val contentResolver: ContentResolver,
    private val dispatchers: DispatcherProvider = DefaultDispatcherProvider()
) : MediaDeletionGateway {

    override suspend fun itemExists(contentUri: String): Boolean = withContext(dispatchers.io) {
        runCatching {
            val uri = Uri.parse(contentUri)
            contentResolver.query(uri, arrayOf(android.provider.BaseColumns._ID), null, null, null)
                ?.use { cursor -> cursor.count > 0 }
                ?: run {
                    // Some document providers don't support _ID projection; check openFileDescriptor
                    contentResolver.openAssetFileDescriptor(uri, "r")?.use { true } ?: false
                }
        }.getOrDefault(false)
    }

    fun isSafDocumentUri(contentUri: String): Boolean =
        contentUri.contains("com.android.externalstorage.documents") ||
            DocumentsContract.isDocumentUri(null, Uri.parse(contentUri))

    /**
     * Builds the official Android 11+ system delete confirmation [PendingIntent] for MediaStore URIs.
     */
    fun createMediaStoreDeleteIntent(mediaStoreItems: List<MediaItem>): PendingIntent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R || mediaStoreItems.isEmpty()) return null
        val uris = mediaStoreItems.mapNotNull { runCatching { Uri.parse(it.contentUri) }.getOrNull() }
        if (uris.isEmpty()) return null
        return MediaStore.createDeleteRequest(contentResolver, uris)
    }

    /**
     * Deletes SAF document-tree items or legacy API 26-29 MediaStore items after explicit user confirmation.
     */
    override suspend fun deleteDirect(items: List<MediaItem>): DeletionOutcome = withContext(dispatchers.io) {
        val deleted = linkedSetOf<Long>()
        val skipped = linkedSetOf<Long>()
        val failed = linkedSetOf<Long>()
        var reclaimed = 0L

        for (item in items) {
            val uri = runCatching { Uri.parse(item.contentUri) }.getOrNull()
            if (uri == null) {
                skipped += item.id
                continue
            }

            val removed = runCatching {
                if (isSafDocumentUri(item.contentUri)) {
                    DocumentsContract.deleteDocument(contentResolver, uri)
                } else {
                    contentResolver.delete(uri, null, null) > 0
                }
            }.getOrElse { false }

            if (removed) {
                deleted += item.id
                reclaimed += item.sizeBytes.coerceAtLeast(0L)
            } else if (!itemExists(item.contentUri)) {
                skipped += item.id
            } else {
                failed += item.id
            }
        }

        val summary = buildString {
            append("Deleted ${deleted.size} item(s)")
            if (skipped.isNotEmpty()) append(", skipped ${skipped.size} stale")
            if (failed.isNotEmpty()) append(", failed ${failed.size}")
            append(".")
        }

        DeletionOutcome(
            deletedIds = deleted,
            skippedIds = skipped,
            failedIds = failed,
            reclaimedBytes = reclaimed,
            message = summary
        )
    }
}
