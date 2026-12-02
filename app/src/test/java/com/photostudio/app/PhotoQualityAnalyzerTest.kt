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
        // A 4000x3000 source decoded at inSampleSize=4 becomes 1000x750.
        // Exercise the same pure coordinate helpers used by analyze(), without
        // depending on Android's Bitmap implementation in local JVM tests.
        val bitmapWidth = 1000
        val bitmapHeight = 750
        val step = PhotoQualityAnalyzer.samplingStep(bitmapWidth, bitmapHeight)
        val xs = PhotoQualityAnalyzer.sampleCoordinates(bitmapWidth, step)
        val ys = PhotoQualityAnalyzer.sampleCoordinates(bitmapHeight, step)

        assertTrue(xs.isNotEmpty())
        assertTrue(ys.isNotEmpty())
        assertTrue(xs.all { it in 0 until bitmapWidth })
        assertTrue(ys.all { it in 0 until bitmapHeight })
        assertTrue(xs.size <= 180)
        assertTrue(ys.size <= 180)
        assertEquals(6, step)
    }
}
