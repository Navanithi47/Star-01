package com.example.clutterx.media

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LaplacianSharpnessTest {
    @Test
    fun scoresSharpEdgePatternHigherThanFlatBlurredImage() {
        val width = 32
        val height = 32
        val flat = FloatArray(width * height) { 128f }
        val checkerboard = FloatArray(width * height) { idx ->
            val x = idx % width
            val y = idx / width
            if ((x + y) % 2 == 0) 240f else 15f
        }

        val flatScore = LaplacianSharpness.scoreFromGrayscale(flat, width, height)
        val sharpScore = LaplacianSharpness.scoreFromGrayscale(checkerboard, width, height)

        assertEquals(0f, flatScore, 0.0001f)
        assertTrue(sharpScore > 0.8f)
    }

    @Test
    fun calculatesPowerOfTwoSampleSizesSafely() {
        assertEquals(1, LaplacianSharpness.calculateSampleSize(200, 150, maxEdgePx = 256))
        assertTrue(LaplacianSharpness.calculateSampleSize(4000, 3000, maxEdgePx = 256) >= 4)
    }
}
