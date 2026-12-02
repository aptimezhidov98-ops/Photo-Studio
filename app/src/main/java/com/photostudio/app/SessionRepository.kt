package com.photostudio.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class SessionShot(val referenceId: String, val photoPath: String? = null, val accepted: Boolean = false, val qualitySummary: String = "", val capturedAt: Long = 0L)
data class PhotoSession(val id: String, val name: String, val createdAt: Long, val updatedAt: Long, val shots: List<SessionShot>, val briefText: String = "") {
    val completedCount: Int get() = shots.count { !it.photoPath.isNullOrBlank() }
}

class SessionRepository(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("photo_studio_sessions", Context.MODE_PRIVATE)
    private val root = File(appContext.filesDir, "photo_sessions").apply { mkdirs() }
    fun all(): List<PhotoSession> = runCatching {
        val array = JSONArray(prefs.getString("sessions", "[]"))
        (0 until array.length()).mapNotNull { decode(array.optJSONObject(it)) }.sortedByDescending { it.updatedAt }
    }.getOrDefault(emptyList())
    fun get(id: String): PhotoSession? = all().firstOrNull { it.id == id }
    fun create(name: String = "Фотосессия ${all().size + 1}"): PhotoSession {
        val now = System.currentTimeMillis()
        val session = PhotoSession(UUID.randomUUID().toString(), name, now, now, ReferencePlan.standard.map { SessionShot(it.id) })
        save(session); return session
    }
    fun save(session: PhotoSession) {
        val current = all().filterNot { it.id == session.id }
        val array = JSONArray()
        (current + session.copy(updatedAt = System.currentTimeMillis())).forEach { array.put(encode(it)) }
        prefs.edit().putString("sessions", array.toString()).apply()
    }
    fun updateShot(session: PhotoSession, shot: SessionShot) =
        save(session.copy(shots = session.shots.map { if (it.referenceId == shot.referenceId) shot else it }))
    fun delete(id: String) {
        val session = get(id) ?: return
        session.shots.mapNotNull { it.photoPath }.forEach { File(it).delete() }
        File(root, id).deleteRecursively()
        val array = JSONArray()
        all().filterNot { it.id == id }.forEach { array.put(encode(it)) }
        prefs.edit().putString("sessions", array.toString()).apply()
    }
    fun photoFile(sessionId: String, referenceId: String): File =
        File(File(root, sessionId).apply { mkdirs() }, "$referenceId.jpg")
    private fun encode(session: PhotoSession) = JSONObject().apply {
        put("id", session.id); put("name", session.name); put("createdAt", session.createdAt); put("updatedAt", session.updatedAt); put("briefText", session.briefText)
        put("shots", JSONArray().apply { session.shots.forEach { shot -> put(JSONObject().apply {
            put("referenceId", shot.referenceId); put("photoPath", shot.photoPath); put("accepted", shot.accepted)
            put("qualitySummary", shot.qualitySummary); put("capturedAt", shot.capturedAt)
        }) } })
    }
    private fun decode(json: JSONObject?): PhotoSession? = runCatching {
        requireNotNull(json); val shots = json.getJSONArray("shots")
        PhotoSession(json.getString("id"), json.optString("name", "Фотосессия"), json.optLong("createdAt"), json.optLong("updatedAt"),
            (0 until shots.length()).mapNotNull { i -> shots.optJSONObject(i)?.let { item ->
                val path = item.optString("photoPath")
                SessionShot(item.getString("referenceId"), path.takeIf { it.isNotBlank() && it != "null" }, item.optBoolean("accepted"),
                    item.optString("qualitySummary"), item.optLong("capturedAt"))
            } }, json.optString("briefText", ""))
    }.getOrNull()
}
