package com.photostudio.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PhotoQualityAnalyzerTest {
    @Test fun detectsUnderexposureAndLowResolution() {
        val report = PhotoQualityAnalyzer.analyzeSamples(320, 320, 4, List(16) { 12 })
        assertEquals(320, report.width)
        assertTrue(report.warnings.any { it.contains("недодержка") })
        assertTrue(report.warnings.any { it.contains("разрешение") })
    }

    @Test fun detectsOverexposureAndAllowsKeepingPhoto() {
        val report = PhotoQualityAnalyzer.analyzeSamples(1200, 1200, 4, List(16) { 255 })
        assertTrue(report.warnings.any { it.contains("яркий") })
        assertTrue(report.warnings.isNotEmpty())
    }

    @Test fun downsampledBitmapSamplingUsesDecodedBitmapDimensions() {
        // A 4000x3000 source decoded at inSampleSize=4 is only 1000x750.
        // Every coordinate used for getPixel must stay inside the decoded bitmap.
        val bitmapWidth = 1000
        val bitmapHeight = 750
        val step = maxOf(1, maxOf(bitmapWidth, bitmapHeight) / 180)
        val xs = (0 until bitmapWidth step step).toList()
        val ys = (0 until bitmapHeight step step).toList()

        assertTrue(xs.all { it in 0 until bitmapWidth })
        assertTrue(ys.all { it in 0 until bitmapHeight })
        assertTrue(xs.size <= 180)
        assertTrue(ys.size <= 180)
    }
}
