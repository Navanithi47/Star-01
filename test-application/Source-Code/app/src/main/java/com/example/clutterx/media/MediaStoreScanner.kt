package com.example.clutterx.media

import android.content.ContentResolver
import android.content.ContentUris
import android.database.Cursor
import android.database.sqlite.SQLiteException
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.OperationCanceledException
import android.provider.MediaStore
import com.example.clutterx.domain.classification.ClassificationThresholds
import com.example.clutterx.domain.model.MediaItem
import com.example.clutterx.domain.repository.ScanProgress
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.yield

/**
 * Queries Android's MediaStore for images and videos visible under granted permissions.
 * Uses chunked processing and [CancellationSignal] so large libraries remain responsive
 * and cancellable. Never walks the filesystem or bypasses Android scoped storage.
 */
class MediaStoreScanner(
    private val contentResolver: ContentResolver,
    private val pageSize: Int = DEFAULT_PAGE_SIZE
) {
    data class ScanOutput(
        val items: List<MediaItem>,
        val skippedCount: Int
    )

    suspend fun scanVisibleMedia(
        nowEpochSeconds: Long,
        thresholds: ClassificationThresholds,
        onProgress: (ScanProgress) -> Unit
    ): ScanOutput {
        val imageCollection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }

        val videoCollection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        }

        val imageCount = safeCount(imageCollection)
        val videoCount = safeCount(videoCollection)
        val estimatedTotal = if (imageCount != null && videoCount != null) {
            imageCount + videoCount
        } else {
            null
        }

        val collected = ArrayList<MediaItem>(estimatedTotal ?: 0)
        var skipped = 0
        var processed = 0

        val imageResult = scanCollection(
            collection = imageCollection,
            isVideo = false,
            phaseLabel = "Scanning photos",
            nowEpochSeconds = nowEpochSeconds,
            thresholds = thresholds,
            processedSoFar = processed,
            estimatedTotal = estimatedTotal,
            onProgress = onProgress
        )
        collected.addAll(imageResult.items)
        skipped += imageResult.skippedCount
        processed += imageResult.processedRows

        val videoResult = scanCollection(
            collection = videoCollection,
            isVideo = true,
            phaseLabel = "Scanning videos",
            nowEpochSeconds = nowEpochSeconds,
            thresholds = thresholds,
            processedSoFar = processed,
            estimatedTotal = estimatedTotal,
            onProgress = onProgress
        )
        collected.addAll(videoResult.items)
        skipped += videoResult.skippedCount

        return ScanOutput(items = collected, skippedCount = skipped)
    }

    private data class CollectionScanResult(
        val items: List<MediaItem>,
        val skippedCount: Int,
        val processedRows: Int
    )

    private suspend fun scanCollection(
        collection: Uri,
        isVideo: Boolean,
        phaseLabel: String,
        nowEpochSeconds: Long,
        thresholds: ClassificationThresholds,
        processedSoFar: Int,
        estimatedTotal: Int?,
        onProgress: (ScanProgress) -> Unit
    ): CollectionScanResult {
        val projection = buildProjection(isVideo)
        val items = ArrayList<MediaItem>()
        var skipped = 0
        var processedRows = 0
        var offset = 0

        val cancellationSignal = CancellationSignal()
        val jobContext = currentCoroutineContext()
        val cancelHandle = jobContext[Job]?.invokeOnCompletion { cause ->
            if (cause is CancellationException && !cancellationSignal.isCanceled) {
                cancellationSignal.cancel()
            }
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                while (true) {
                    jobContext.ensureActive()
                    val queryArgs = Bundle().apply {
                        putStringArray(
                            ContentResolver.QUERY_ARG_SORT_COLUMNS,
                            arrayOf(MediaStore.MediaColumns.DATE_MODIFIED)
                        )
                        putInt(
                            ContentResolver.QUERY_ARG_SORT_DIRECTION,
                            ContentResolver.QUERY_SORT_DIRECTION_DESCENDING
                        )
                        putInt(ContentResolver.QUERY_ARG_LIMIT, pageSize)
                        putInt(ContentResolver.QUERY_ARG_OFFSET, offset)
                    }

                    val cursor = contentResolver.query(
                        collection,
                        projection,
                        queryArgs,
                        cancellationSignal
                    ) ?: break

                    val pageRows = cursor.use { c ->
                        readCursorRows(
                            cursor = c,
                            collection = collection,
                            isVideo = isVideo,
                            nowEpochSeconds = nowEpochSeconds,
                            thresholds = thresholds,
                            onItem = { items.add(it) },
                            onSkipped = { skipped++ }
                        )
                    }

                    processedRows += pageRows.readCount
                    offset += pageRows.readCount

                    onProgress(
                        ScanProgress(
                            phase = phaseLabel,
                            processedItems = processedSoFar + processedRows,
                            totalItems = estimatedTotal,
                            currentItemName = pageRows.lastName
                        )
                    )

                    if (pageRows.readCount < pageSize) break
                    yield()
                }
            } else {
                jobContext.ensureActive()
                val sortOrder = "${MediaStore.MediaColumns.DATE_MODIFIED} DESC"
                val cursor = contentResolver.query(
                    collection,
                    projection,
                    null,
                    null,
                    sortOrder,
                    cancellationSignal
                ) ?: return CollectionScanResult(items, skipped, 0)

                cursor.use { c ->
                    val cols = resolveColumns(c, isVideo)
                    var chunkCount = 0
                    var lastName: String? = null
                    while (c.moveToNext()) {
                        jobContext.ensureActive()
                        val mapped = readSingleRow(c, cols, collection, isVideo, nowEpochSeconds, thresholds)
                        if (mapped != null) {
                            items.add(mapped)
                            lastName = mapped.displayName
                        } else {
                            skipped++
                        }
                        processedRows++
                        chunkCount++
                        if (chunkCount >= pageSize) {
                            onProgress(
                                ScanProgress(
                                    phase = phaseLabel,
                                    processedItems = processedSoFar + processedRows,
                                    totalItems = estimatedTotal,
                                    currentItemName = lastName
                                )
                            )
                            chunkCount = 0
                            yield()
                        }
                    }
                    if (chunkCount > 0) {
                        onProgress(
                            ScanProgress(
                                phase = phaseLabel,
                                processedItems = processedSoFar + processedRows,
                                totalItems = estimatedTotal,
                                currentItemName = lastName
                            )
                        )
                    }
                }
            }
        } catch (_: OperationCanceledException) {
            throw CancellationException("Media scan cancelled")
        } catch (_: SecurityException) {
            // Permission revoked or unavailable for this media type; return safely without crashing.
            skipped++
        } catch (_: IllegalArgumentException) {
            // Vendor MediaStore rejected a query argument; fail gracefully for this collection.
            skipped++
        } catch (_: SQLiteException) {
            // Underlying MediaStore database error or deleted entry mid-query.
            skipped++
        } finally {
            cancelHandle?.dispose()
            if (!cancellationSignal.isCanceled) {
                cancellationSignal.cancel()
            }
        }

        return CollectionScanResult(items, skipped, processedRows)
    }

    private data class PageReadResult(val readCount: Int, val lastName: String?)

    private suspend fun readCursorRows(
        cursor: Cursor,
        collection: Uri,
        isVideo: Boolean,
        nowEpochSeconds: Long,
        thresholds: ClassificationThresholds,
        onItem: (MediaItem) -> Unit,
        onSkipped: () -> Unit
    ): PageReadResult {
        val cols = resolveColumns(cursor, isVideo)
        var readCount = 0
        var lastName: String? = null
        val jobContext = currentCoroutineContext()

        while (cursor.moveToNext()) {
            jobContext.ensureActive()
            readCount++
            val mapped = readSingleRow(cursor, cols, collection, isVideo, nowEpochSeconds, thresholds)
            if (mapped != null) {
                onItem(mapped)
                lastName = mapped.displayName
            } else {
                onSkipped()
            }
        }
        return PageReadResult(readCount = readCount, lastName = lastName)
    }

    private fun readSingleRow(
        cursor: Cursor,
        cols: ColumnIndices,
        collection: Uri,
        isVideo: Boolean,
        nowEpochSeconds: Long,
        thresholds: ClassificationThresholds
    ): MediaItem? = runCatching {
        val id = if (cols.id >= 0 && !cursor.isNull(cols.id)) cursor.getLong(cols.id) else return null
        val contentUri = ContentUris.withAppendedId(collection, id).toString()
        val row = RawMediaRow(
            id = id,
            contentUri = contentUri,
            displayName = cols.displayName.takeIf { it >= 0 && !cursor.isNull(it) }?.let(cursor::getString),
            mimeType = cols.mimeType.takeIf { it >= 0 && !cursor.isNull(it) }?.let(cursor::getString),
            sizeBytes = if (cols.size >= 0 && !cursor.isNull(cols.size)) cursor.getLong(cols.size) else 0L,
            dateAddedEpochSeconds = if (cols.dateAdded >= 0 && !cursor.isNull(cols.dateAdded)) {
                cursor.getLong(cols.dateAdded)
            } else {
                0L
            },
            dateModifiedEpochSeconds = if (cols.dateModified >= 0 && !cursor.isNull(cols.dateModified)) {
                cursor.getLong(cols.dateModified)
            } else {
                0L
            },
            durationMillis = if (isVideo && cols.duration >= 0 && !cursor.isNull(cols.duration)) {
                cursor.getLong(cols.duration)
            } else {
                null
            },
            widthPx = if (cols.width >= 0 && !cursor.isNull(cols.width)) cursor.getInt(cols.width) else null,
            heightPx = if (cols.height >= 0 && !cursor.isNull(cols.height)) cursor.getInt(cols.height) else null,
            relativePath = if (cols.relativePath >= 0 && !cursor.isNull(cols.relativePath)) {
                cursor.getString(cols.relativePath)
            } else {
                null
            },
            bucketName = if (cols.bucketName >= 0 && !cursor.isNull(cols.bucketName)) {
                cursor.getString(cols.bucketName)
            } else {
                null
            },
            isVideo = isVideo
        )
        MediaRowMapper.mapToMediaItem(row, nowEpochSeconds, thresholds)
    }.getOrNull()

    private fun safeCount(collection: Uri): Int? = runCatching {
        contentResolver.query(
            collection,
            arrayOf(MediaStore.MediaColumns._ID),
            null,
            null,
            null
        )?.use { it.count }
    }.getOrNull()

    private fun buildProjection(isVideo: Boolean): Array<String> = buildList {
        add(MediaStore.MediaColumns._ID)
        add(MediaStore.MediaColumns.DISPLAY_NAME)
        add(MediaStore.MediaColumns.MIME_TYPE)
        add(MediaStore.MediaColumns.SIZE)
        add(MediaStore.MediaColumns.DATE_ADDED)
        add(MediaStore.MediaColumns.DATE_MODIFIED)
        add(MediaStore.MediaColumns.WIDTH)
        add(MediaStore.MediaColumns.HEIGHT)
        add(MediaStore.MediaColumns.BUCKET_DISPLAY_NAME)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            add(MediaStore.MediaColumns.RELATIVE_PATH)
        }
        if (isVideo) {
            add(MediaStore.Video.VideoColumns.DURATION)
        }
    }.toTypedArray()

    private data class ColumnIndices(
        val id: Int,
        val displayName: Int,
        val mimeType: Int,
        val size: Int,
        val dateAdded: Int,
        val dateModified: Int,
        val width: Int,
        val height: Int,
        val bucketName: Int,
        val relativePath: Int,
        val duration: Int
    )

    private fun resolveColumns(cursor: Cursor, isVideo: Boolean): ColumnIndices = ColumnIndices(
        id = cursor.getColumnIndex(MediaStore.MediaColumns._ID),
        displayName = cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME),
        mimeType = cursor.getColumnIndex(MediaStore.MediaColumns.MIME_TYPE),
        size = cursor.getColumnIndex(MediaStore.MediaColumns.SIZE),
        dateAdded = cursor.getColumnIndex(MediaStore.MediaColumns.DATE_ADDED),
        dateModified = cursor.getColumnIndex(MediaStore.MediaColumns.DATE_MODIFIED),
        width = cursor.getColumnIndex(MediaStore.MediaColumns.WIDTH),
        height = cursor.getColumnIndex(MediaStore.MediaColumns.HEIGHT),
        bucketName = cursor.getColumnIndex(MediaStore.MediaColumns.BUCKET_DISPLAY_NAME),
        relativePath = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            cursor.getColumnIndex(MediaStore.MediaColumns.RELATIVE_PATH)
        } else {
            -1
        },
        duration = if (isVideo) cursor.getColumnIndex(MediaStore.Video.VideoColumns.DURATION) else -1
    )

    companion object {
        const val DEFAULT_PAGE_SIZE = 200
    }
}
