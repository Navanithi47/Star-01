package com.example.clutterx.media

import android.content.ContentResolver
import android.net.Uri
import com.example.clutterx.domain.model.DuplicateGroup
import com.example.clutterx.domain.model.MediaItem
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest

/**
 * Result of exact duplicate detection, including any non-fatal read errors.
 */
data class DuplicateDetectionResult(
    val groups: List<DuplicateGroup>,
    val failedReads: Int = 0,
    val errorMessage: String? = null
)

/**
 * Pure Kotlin exact duplicate grouper using file size as a pre-filter and streaming SHA-256
 * hashes for confirmation. Never selects files for deletion automatically.
 */
class ExactDuplicateGrouper(
    private val streamOpener: (MediaItem) -> InputStream?,
    private val bufferSizeBytes: Int = DEFAULT_BUFFER_SIZE
) {
    suspend fun findExactDuplicates(
        items: List<MediaItem>,
        onItemHashed: ((processed: Int, totalCandidates: Int, itemName: String) -> Unit)? = null
    ): DuplicateDetectionResult {
        val sizeBuckets = items
            .asSequence()
            .filter { it.isImage && it.sizeBytes > 0L && it.contentUri.isNotBlank() }
            .groupBy { it.sizeBytes }
            .values
            .filter { it.size >= 2 }

        val candidates = sizeBuckets.flatten()
        if (candidates.isEmpty()) {
            return DuplicateDetectionResult(groups = emptyList())
        }

        val byHash = linkedMapOf<String, MutableList<MediaItem>>()
        var failedReads = 0
        var processed = 0
        val jobContext = currentCoroutineContext()

        for (bucket in sizeBuckets) {
            for (item in bucket) {
                jobContext.ensureActive()
                processed++
                onItemHashed?.invoke(processed, candidates.size, item.displayName)

                val hash = try {
                    streamOpener(item)?.use { input ->
                        sha256Hex(input, bufferSizeBytes)
                    }
                } catch (_: SecurityException) {
                    failedReads++
                    null
                } catch (_: IOException) {
                    failedReads++
                    null
                } catch (_: IllegalArgumentException) {
                    failedReads++
                    null
                }

                if (hash != null) {
                    byHash.getOrPut(hash) { mutableListOf() }.add(item)
                }
            }
        }

        val groups = byHash.entries
            .filter { it.value.size >= 2 }
            .map { (hash, groupItems) ->
                val sorted = groupItems.sortedWith(
                    compareByDescending<MediaItem> { it.pixelCount ?: 0L }
                        .thenBy { it.dateAddedEpochSeconds.takeIf { d -> d > 0L } ?: Long.MAX_VALUE }
                        .thenBy { it.id }
                )
                DuplicateGroup(
                    id = hash.take(16),
                    items = sorted,
                    recommendedKeepId = sorted.firstOrNull()?.id
                )
            }
            .sortedByDescending { it.recoverableBytes }

        val errorMessage = if (failedReads > 0) {
            "Could not hash $failedReads file(s) due to read or permission errors; unreadable items were skipped."
        } else {
            null
        }

        return DuplicateDetectionResult(
            groups = groups,
            failedReads = failedReads,
            errorMessage = errorMessage
        )
    }

    companion object {
        const val DEFAULT_BUFFER_SIZE = 8192

        fun sha256Hex(input: InputStream, bufferSize: Int = DEFAULT_BUFFER_SIZE): String {
            val digest = MessageDigest.getInstance("SHA-256")
            val buffer = ByteArray(bufferSize)
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
            return digest.digest().joinToString(separator = "") { byte ->
                "%02x".format(byte)
            }
        }
    }
}

/**
 * Android [ContentResolver]-backed factory for [ExactDuplicateGrouper].
 */
fun createAndroidDuplicateGrouper(contentResolver: ContentResolver): ExactDuplicateGrouper =
    ExactDuplicateGrouper(
        streamOpener = { item ->
            contentResolver.openInputStream(Uri.parse(item.contentUri))
        }
    )
