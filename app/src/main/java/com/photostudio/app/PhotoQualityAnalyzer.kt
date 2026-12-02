package com.photostudio.app

import android.graphics.Bitmap
import kotlin.math.max

data class PhotoQualityReport(val width: Int, val height: Int, val brightness: Double, val clippedPercent: Double, val sharpness: Double, val warnings: List<String>) {
    val summary: String get() = if (warnings.isEmpty()) "Технических предупреждений нет" else warnings.joinToString("; ")
}

object PhotoQualityAnalyzer {
    fun analyze(bitmap: Bitmap, sourceWidth: Int = bitmap.width, sourceHeight: Int = bitmap.height): PhotoQualityReport {
        // BitmapFactory may decode a downsampled bitmap. Pixel coordinates must
        // always come from the decoded bitmap, while source dimensions are kept
        // only for the resolution report.
        val sampleStep = max(1, max(bitmap.width, bitmap.height) / 180)
        val gray = ArrayList<Int>()
        var columns = 0
        for (y in 0 until bitmap.height step sampleStep) {
            var row = 0
            for (x in 0 until bitmap.width step sampleStep) {
                val c = bitmap.getPixel(x, y)
                gray.add((0.299 * ((c shr 16) and 255) + 0.587 * ((c shr 8) and 255) + 0.114 * (c and 255)).toInt())
                row++
            }
            if (columns == 0) columns = row
        }
        return analyzeSamples(sourceWidth, sourceHeight, columns, gray)
    }

    internal fun analyzeSamples(width: Int, height: Int, columns: Int, gray: List<Int>): PhotoQualityReport {
        val count = gray.size
        val brightness = if (count == 0) 0.0 else gray.average()
        val clipped = gray.count { it < 8 || it > 247 }
        val clippedPercent = if (count == 0) 0.0 else clipped * 100.0 / count
        val rows = if (columns == 0) 0 else count / columns
        var lapSum = 0.0
        var lapSquared = 0.0
        var lapCount = 0
        if (columns > 2 && rows > 2) for (y in 1 until rows - 1) for (x in 1 until columns - 1) {
            val i = y * columns + x
            val v = 4 * gray[i] - gray[i - 1] - gray[i + 1] - gray[i - columns] - gray[i + columns]
            lapSum += v
            lapSquared += v * v
            lapCount++
        }
        val mean = if (lapCount == 0) 0.0 else lapSum / lapCount
        val sharpness = if (lapCount == 0) 0.0 else max(0.0, lapSquared / lapCount - mean * mean)
        val warnings = buildList {
            if (width < 900 || height < 900) add("Невысокое разрешение")
            if (brightness < 55) add("Возможна недодержка или недостаток света")
            if (brightness > 205) add("Возможен слишком яркий кадр")
            if (clippedPercent > 18) add("Много пересвеченных или слишком тёмных участков")
            if (sharpness < 35) add("Возможна недостаточная резкость")
        }
        return PhotoQualityReport(width, height, brightness, clippedPercent, sharpness, warnings)
    }
}
