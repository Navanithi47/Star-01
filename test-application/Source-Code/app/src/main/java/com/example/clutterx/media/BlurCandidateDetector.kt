package com.example.clutterx.media

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.clutterx.domain.classification.ClassificationThresholds
import com.example.clutterx.domain.model.MediaItem
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlin.math.max
import kotlin.math.min

/**
 * Pure Kotlin Laplacian variance sharpness scorer.
 * Produces a normalized score in `[0f, 1f]` where lower scores indicate flatter/blurrier images.
 * Results are heuristics for **possible blurry candidates**, not guaranteed diagnoses.
 */
object LaplacianSharpness {
    private const val REFERENCE_VARIANCE = 800.0

    fun scoreFromGrayscale(luminance: FloatArray, width: Int, height: Int): Float {
        if (width < 3 || height < 3 || luminance.size < width * height) return 1f

        var sum = 0.0
        var sumSq = 0.0
        var count = 0

        for (y in 1 until (height - 1)) {
            val rowOffset = y * width
            for (x in 1 until (width - 1)) {
                val idx = rowOffset + x
                val center = luminance[idx].toDouble()
                val laplacian = (
                    luminance[idx - width] +
                        luminance[idx + width] +
                        luminance[idx - 1] +
                        luminance[idx + 1] -
                        4.0 * center
                    )
                sum += laplacian
                sumSq += laplacian * laplacian
                count++
            }
        }

        if (count <= 0) return 1f
        val mean = sum / count
        val variance = (sumSq / count) - (mean * mean)
        return (variance / REFERENCE_VARIANCE).toFloat().coerceIn(0f, 1f)
    }

    fun calculateSampleSize(width: Int, height: Int, maxEdgePx: Int = 256): Int {
        if (width <= 0 || height <= 0) return 1
        var sampleSize = 1
        var halfW = width / 2
        var halfH = height / 2
        while (max(halfW, halfH) / sampleSize >= maxEdgePx) {
            sampleSize *= 2
        }
        return sampleSize.coerceAtLeast(1)
    }
}

/**
 * On-device, memory-bounded blurry-photo candidate detector.
 */
interface BlurCandidateAnalyzer {
    suspend fun scoreImages(
        items: List<MediaItem>,
        onScored: ((processed: Int, total: Int, itemName: String) -> Unit)? = null
    ): Map<Long, Float>
}

class AndroidBlurCandidateDetector(
    private val contentResolver: ContentResolver,
    private val maxEdgePx: Int = 256,
    private val maxBitmapBytes: Long = 80L * 1000L * 1000L
) : BlurCandidateAnalyzer {

    override suspend fun scoreImages(
        items: List<MediaItem>,
        onScored: ((processed: Int, total: Int, itemName: String) -> Unit)?
    ): Map<Long, Float> {
        val candidates = items.filter {
            it.isImage && it.sizeBytes in 1L..maxBitmapBytes && it.contentUri.isNotBlank()
        }
        if (candidates.isEmpty()) return emptyMap()

        val scores = LinkedHashMap<Long, Float>(candidates.size)
        val jobContext = currentCoroutineContext()

        candidates.forEachIndexed { index, item ->
            jobContext.ensureActive()
            onScored?.invoke(index + 1, candidates.size, item.displayName)
            val score = runCatching { computeBlurScore(Uri.parse(item.contentUri)) }.getOrNull()
            if (score != null) {
                scores[item.id] = score
            }
        }
        return scores
    }

    private fun computeBlurScore(uri: Uri): Float? {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        } ?: return null

        val outW = boundsOpts.outWidth
        val outH = boundsOpts.outHeight
        if (outW <= 0 || outH <= 0) return null

        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = LaplacianSharpness.calculateSampleSize(outW, outH, maxEdgePx)
            inPreferredConfig = Bitmap.Config.RGB_565
        }

        val bitmap = contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return null

        return try {
            val w = min(bitmap.width, maxEdgePx * 2)
            val h = min(bitmap.height, maxEdgePx * 2)
            if (w < 3 || h < 3) return null

            val pixels = IntArray(w * h)
            bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
            val luminance = FloatArray(pixels.size)
            for (i in pixels.indices) {
                val px = pixels[i]
                val r = (px shr 16) and 0xFF
                val g = (px shr 8) and 0xFF
                val b = px and 0xFF
                luminance[i] = 0.299f * r + 0.587f * g + 0.114f * b
            }
            LaplacianSharpness.scoreFromGrayscale(luminance, w, h)
        } finally {
            bitmap.recycle()
        }
    }

    companion object {
        fun isCandidate(score: Float?, threshold: Float = ClassificationThresholds.DEFAULT_BLUR_SCORE_THRESHOLD): Boolean =
            score != null && score < threshold
    }
}
