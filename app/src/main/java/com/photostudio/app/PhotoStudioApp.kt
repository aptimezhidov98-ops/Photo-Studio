package com.photostudio.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import java.io.File
import java.util.Locale

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun PhotoStudioApp() {
    val context = LocalContext.current
    val repository = remember { SessionRepository(context) }
    var sessions by remember { mutableStateOf(repository.all()) }
    var activeId by remember { mutableStateOf(sessions.firstOrNull()?.id) }
    var cameraReference by remember { mutableStateOf<String?>(null) }
    var pendingGalleryReference by remember { mutableStateOf<String?>(null) }
    var reuseReference by remember { mutableStateOf<String?>(null) }
    var request by remember { mutableStateOf("") }
    var brief by remember { mutableStateOf(PromptBrief()) }
    var showPrompt by remember { mutableStateOf(false) }
    val settings = remember { context.getSharedPreferences("photo_studio_settings", 0) }
    var voiceGuide by remember { mutableStateOf(settings.getBoolean("voice_guide", false)) }
    var exportSession by remember { mutableStateOf<PhotoSession?>(null) }
    var notice by remember { mutableStateOf("") }
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    val active = sessions.firstOrNull { it.id == activeId }

    LaunchedEffect(activeId) {
        request = active?.briefText.orEmpty()
        brief = LocalPromptParser.analyze(request)
        showPrompt = false
    }

    fun refresh(id: String? = activeId) {
        sessions = repository.all()
        activeId = id?.takeIf { key -> sessions.any { it.id == key } } ?: sessions.firstOrNull()?.id
    }
    fun saveShot(session: PhotoSession, shot: SessionShot) {
        repository.updateShot(session, shot)
        refresh(session.id)
    }

    val speechIntent = remember { Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ru-RU")
        putExtra(RecognizerIntent.EXTRA_PROMPT, "Опишите желаемую фотосессию")
    } }
    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
            val updated = listOf(request, spoken).filter { it.isNotBlank() }.joinToString(" ")
            request = updated
            showPrompt = false
            active?.let { repository.save(it.copy(briefText = updated)); refresh(it.id) }
        }
    }
    val audioPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) runCatching { speechLauncher.launch(speechIntent) }.onFailure { notice = "Голосовой ввод недоступен на этом устройстве" }
        else notice = "Для голосового ввода требуется разрешение на микрофон"
    }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val referenceId = pendingGalleryReference
        val target = active
        if (uri != null && referenceId != null && target != null) {
            runCatching {
                val destination = repository.photoFile(target.id, referenceId)
                context.contentResolver.openInputStream(uri)?.use { input -> destination.outputStream().use { output -> input.copyTo(output) } }
                    ?: error("Не удалось прочитать выбранное фото")
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(destination.absolutePath, bounds)
                val bitmap = BitmapFactory.Options().run { inSampleSize = 4; BitmapFactory.decodeFile(destination.absolutePath, this) }
                val report = bitmap?.let { PhotoQualityAnalyzer.analyze(it, bounds.outWidth, bounds.outHeight) }
                saveShot(target, SessionShot(referenceId, destination.absolutePath, true, report?.summary ?: "Фото сохранено", System.currentTimeMillis()))
                bitmap?.recycle()
                notice = report?.summary ?: "Фото импортировано"
            }.onFailure { notice = "Не удалось импортировать фото: ${it.localizedMessage}" }
        }
        pendingGalleryReference = null
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        val target = exportSession
        if (uri != null && target != null) {
            runCatching { SessionExporter.export(context, uri, target, LocalPromptParser.analyze(target.briefText).toPrompt()) }
                .onSuccess { notice = "Архив сохранён. Фотографий: $it" }
                .onFailure { notice = "Не удалось создать архив: ${it.localizedMessage}" }
        }
        exportSession = null
    }

    DisposableEffect(voiceGuide) {
        var tts: TextToSpeech? = null
        if (voiceGuide) tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("ru", "RU")
                tts?.speak("Выберите задание, сделайте фотографию и оцените результат. Предупреждения о качестве не запрещают сохранить снимок.", TextToSpeech.QUEUE_FLUSH, null, "photo-studio-guide")
            }
        }
        onDispose { tts?.stop(); tts?.shutdown() }
    }

    if (cameraReference != null && active != null) {
        val shot = ReferencePlan.standard.firstOrNull { it.id == cameraReference }
        CameraCaptureScreen(
            outputFile = repository.photoFile(active.id, cameraReference!!),
            title = shot?.title ?: "Съёмка референса",
            onCancel = { cameraReference = null },
            onCaptured = { file ->
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.absolutePath, bounds)
                val bitmap = BitmapFactory.Options().run { inSampleSize = 4; BitmapFactory.decodeFile(file.absolutePath, this) }
                val report = bitmap?.let { PhotoQualityAnalyzer.analyze(it, bounds.outWidth, bounds.outHeight) }
                saveShot(active, SessionShot(cameraReference!!, file.absolutePath, true, report?.summary ?: "Не удалось проверить изображение", System.currentTimeMillis()))
                bitmap?.recycle()
                notice = report?.summary ?: "Фото сохранено; проверка качества недоступна"
                cameraReference = null
            }
        )
        return
    }

    if (reuseReference != null && active != null) {
        val referenceId = reuseReference!!
        val reusable = sessions.filter { it.id != active.id }.flatMap { source ->
            source.shots.filter { !it.photoPath.isNullOrBlank() && File(it.photoPath).isFile }.map { source to it }
        }
        AlertDialog(
            onDismissRequest = { reuseReference = null },
            title = { Text("Повторно использовать фотографию") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (reusable.isEmpty()) Text("В других фотосессиях пока нет сохранённых фотографий.")
                    reusable.forEach { (source, shot) ->
                        TextButton(onClick = {
                            runCatching {
                                val destination = repository.photoFile(active.id, referenceId)
                                File(shot.photoPath!!).copyTo(destination, overwrite = true)
                                saveShot(active, SessionShot(referenceId, destination.absolutePath, true, shot.qualitySummary, shot.capturedAt))
                                notice = "Фотография скопирована из «${source.name}»"
                            }.onFailure { notice = "Не удалось повторно использовать фото: ${it.localizedMessage}" }
                            reuseReference = null
                        }) {
                            Column(Modifier.fillMaxWidth()) {
                                Text("${source.name} — ${ReferencePlan.standard.firstOrNull { it.id == shot.referenceId }?.title ?: shot.referenceId}")
                                Text(shot.qualitySummary, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { reuseReference = null }) { Text("Закрыть") } }
        )
    }

    Scaffold(topBar = {
        TopAppBar(title = {
            Column {
                Text("PHOTO STUDIO", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Локальная подготовка фотосессии", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        })
    }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Мои фотосессии", style = MaterialTheme.typography.titleLarge)
                            Button(onClick = { val created = repository.create(); refresh(created.id) }) { Text("Новая") }
                        }
                        sessions.forEach { session ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                TextButton(onClick = { activeId = session.id }, modifier = Modifier.weight(1f)) {
                                    Column(Modifier.fillMaxWidth()) {
                                        Text(if (session.id == activeId) "● ${session.name}" else session.name, fontWeight = FontWeight.SemiBold)
                                        Text("Снимков: ${session.completedCount} / ${session.shots.size}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                TextButton(onClick = { repository.delete(session.id); refresh(if (activeId == session.id) null else activeId) }) { Text("Удалить") }
                            }
                        }
                        if (sessions.isEmpty()) Text("Создайте первую фотосессию.")
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Опишите желаемую фотосессию", style = MaterialTheme.typography.titleLarge)
                        OutlinedTextField(
                            value = request, onValueChange = { value ->
                                request = value
                                showPrompt = false
                                active?.let { repository.save(it.copy(briefText = value)); refresh(it.id) }
                            }, modifier = Modifier.fillMaxWidth(),
                            minLines = 3, placeholder = { Text("Например: деловые фотографии врача в костюме и белом халате, часть серьёзные, часть с улыбкой…") }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                    runCatching { speechLauncher.launch(speechIntent) }.onFailure { notice = "Голосовой ввод недоступен на этом устройстве" }
                                } else audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }, modifier = Modifier.weight(1f)) { Text("🎙 Голос") }
                            Button(onClick = { brief = LocalPromptParser.analyze(request); showPrompt = true }, enabled = request.isNotBlank(), modifier = Modifier.weight(1f)) { Text("Собрать промпт") }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(checked = voiceGuide, onCheckedChange = { voiceGuide = it; settings.edit().putBoolean("voice_guide", it).apply() })
                            Spacer(Modifier.width(8.dp))
                            Text("Голосовой инструктор")
                        }
                        if (showPrompt) {
                            Text("Промпт для внешней нейросети", style = MaterialTheme.typography.titleMedium)
                            Text(brief.toPrompt(), style = MaterialTheme.typography.bodySmall)
                            OutlinedButton(onClick = { clipboard.setText(AnnotatedString(brief.toPrompt())); notice = "Промпт скопирован" }, modifier = Modifier.fillMaxWidth()) { Text("Скопировать промпт") }
                        }
                    }
                }
            }

            if (active != null) {
                item {
                    Text("Референсы внешности", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                    Text("Отметьте нужные кадры и снимайте их прямо в приложении. Все предупреждения качества рекомендательные.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                items(ReferencePlan.standard, key = { it.id }) { shot ->
                    val saved = active.shots.firstOrNull { it.referenceId == shot.id } ?: SessionShot(shot.id)
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(shot.title, fontWeight = FontWeight.SemiBold)
                                    Text(shot.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Checkbox(checked = saved.accepted, onCheckedChange = { checked -> saveShot(active, saved.copy(accepted = checked)) })
                            }
                            if (!saved.photoPath.isNullOrBlank() && File(saved.photoPath).exists()) {
                                AsyncImage(model = File(saved.photoPath), contentDescription = shot.title, modifier = Modifier.fillMaxWidth().height(170.dp))
                                Text(saved.qualitySummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                                TextButton(onClick = {
                                    File(saved.photoPath).delete()
                                    saveShot(active, saved.copy(photoPath = null, accepted = false, qualitySummary = "", capturedAt = 0L))
                                    notice = "Фотография удалена из этого задания"
                                }) { Text("Удалить фотографию") }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { cameraReference = shot.id }, modifier = Modifier.weight(1f)) {
                                    Text(if (saved.photoPath.isNullOrBlank()) "Камера" else "Переснять")
                                }
                                OutlinedButton(onClick = { pendingGalleryReference = shot.id; galleryLauncher.launch("image/*") }, modifier = Modifier.weight(1f)) { Text("Галерея") }
                            }
                            TextButton(onClick = { reuseReference = shot.id }) { Text("Взять из другой фотосессии") }
                        }
                    }
                }
                item {
                    Text("Готово: ${active.completedCount} из ${active.shots.size}", fontWeight = FontWeight.SemiBold)
                    Button(onClick = {
                        exportSession = active
                        exportLauncher.launch("${active.name.replace(Regex("[^А-Яа-яA-Za-z0-9_-]"), "_")}.zip")
                    }, modifier = Modifier.fillMaxWidth()) { Text("Экспортировать ZIP") }
                    Text("В архив войдут фотографии, MASTER_PROMPT.txt, PHOTO_MANIFEST.txt и инструкция.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (notice.isNotBlank()) item { Text(notice, color = MaterialTheme.colorScheme.tertiary) }
        }
    }
}
