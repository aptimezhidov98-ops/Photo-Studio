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
}
