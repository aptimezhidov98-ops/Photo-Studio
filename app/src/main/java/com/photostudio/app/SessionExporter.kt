package com.photostudio.app

import android.content.Context
import android.net.Uri
import java.io.BufferedOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object SessionExporter {
    fun export(context: Context, destination: Uri, session: PhotoSession, prompt: String): Int {
        val output = context.contentResolver.openOutputStream(destination) ?: error("Не удалось открыть место сохранения")
        var photoCount = 0
        ZipOutputStream(BufferedOutputStream(output)).use { zip ->
            zip.putText("MASTER_PROMPT.txt", prompt)
            val manifest = buildString {
                appendLine("PHOTO STUDIO — PHOTO MANIFEST")
                appendLine("Session: ${session.name}")
                appendLine("Created: ${session.createdAt}")
                appendLine()
                session.shots.forEach { shot ->
                    val file = shot.photoPath?.let(::File)
                    appendLine("${shot.referenceId}: ${if (shot.accepted && file?.isFile == true) "included" else "not selected or not captured"}")
                    if (shot.qualitySummary.isNotBlank()) appendLine("  Quality: ${shot.qualitySummary}")
                    if (shot.accepted && file?.isFile == true) photoCount++
                }
            }
            zip.putText("PHOTO_MANIFEST.txt", manifest)
            zip.putText("GUIDE.txt", "Загрузите фотографии из папки references вместе с MASTER_PROMPT.txt во внешнюю систему генерации изображений. Используйте фото как референсы личности. Позы и композиции итоговых кадров выбирает внешняя модель. Фотографии остаются на устройстве, пока вы сами не экспортируете архив.")
            session.shots.forEach { shot ->
                val file = shot.photoPath?.let(::File)
                if (shot.accepted && file?.isFile == true) {
                    zip.putNextEntry(ZipEntry("references/${shot.referenceId}.jpg"))
                    file.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            }
        }
        return photoCount
    }
    private fun ZipOutputStream.putText(name: String, text: String) {
        putNextEntry(ZipEntry(name)); write(text.toByteArray(Charsets.UTF_8)); closeEntry()
    }
}
