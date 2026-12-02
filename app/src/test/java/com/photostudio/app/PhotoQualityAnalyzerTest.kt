package com.photostudio.app

import android.graphics.Bitmap
import android.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PhotoQualityAnalyzerTest {
    @Test fun reportsDimensionsAndDarkImageWarning() {
        val bitmap = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.BLACK)
        val report = PhotoQualityAnalyzer.analyze(bitmap)
        assertEquals(64, report.width)
        assertTrue(report.warnings.any { it.contains("недодержка") })
    }
    @Test fun warnsAboutBrightImageWithoutRejectingIt() {
        val bitmap = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.WHITE)
        assertTrue(PhotoQualityAnalyzer.analyze(bitmap).warnings.isNotEmpty())
    }
}
