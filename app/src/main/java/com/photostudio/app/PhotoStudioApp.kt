package com.photostudio.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun PhotoStudioApp() {
    var request by remember { mutableStateOf("") }
    var brief by remember { mutableStateOf(PromptBrief()) }
    var showPrompt by remember { mutableStateOf(false) }
    var accepted by remember { mutableStateOf(setOf<String>()) }
    val clipboard = LocalClipboardManager.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Column {
                    Text("PHOTO STUDIO", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Подготовка референсов и промптов", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(24.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Какую фотосессию вы хотите?", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                        Text("Опишите своими словами. Можно написать запрос или использовать голосовой ввод клавиатуры Android.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(
                            value = request, onValueChange = { request = it },
                            modifier = Modifier.fillMaxWidth(), minLines = 4,
                            placeholder = { Text("Например: хочу деловые фотографии для работы в костюме, часть серьёзные, часть с улыбкой, несколько уверенных и необычных кадров…") }
                        )
                        Button(
                            onClick = { brief = LocalPromptParser.analyze(request); showPrompt = false },
                            enabled = request.isNotBlank(), modifier = Modifier.fillMaxWidth()
                        ) { Text("Подготовить запрос") }
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(24.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Что будет делать приложение", style = MaterialTheme.typography.titleLarge)
                        Text("Соберёт референсы вашей внешности, проверит их техническое качество и подготовит подробное задание. Позы и композиции итоговых фотографий подберёт внешняя нейросеть.")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            AssistChip(onClick = {}, label = { Text("Без встроенного ИИ") })
                            AssistChip(onClick = {}, label = { Text("Локальная обработка") })
                        }
                    }
                }
            }
            if (request.isNotBlank()) {
                item {
                    Card(shape = RoundedCornerShape(24.dp)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Как приложение поняло запрос", style = MaterialTheme.typography.titleLarge)
                            SummaryLine("Назначение", brief.purpose)
                            SummaryLine("Стиль", brief.style)
                            SummaryLine("Одежда", brief.wardrobe)
                            SummaryLine("Настроение", brief.mood)
                            SummaryLine("Разнообразие", brief.variety)
                            if (LocalPromptParser.clarificationNeeded(request)) {
                                Text("Запрос может быть неоднозначным. Уточните назначение, одежду или желаемый характер фотографий.", color = MaterialTheme.colorScheme.tertiary)
                            }
                            OutlinedButton(onClick = { showPrompt = true }, modifier = Modifier.fillMaxWidth()) { Text("Сформировать промпт") }
                        }
                    }
                }
            }
            if (showPrompt) {
                item {
                    Card(shape = RoundedCornerShape(24.dp)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Промпт для внешней нейросети", style = MaterialTheme.typography.titleLarge)
                            Text(brief.toPrompt(), style = MaterialTheme.typography.bodyMedium)
                            Button(onClick = { clipboard.setText(AnnotatedString(brief.toPrompt())) }, modifier = Modifier.fillMaxWidth()) { Text("Скопировать промпт") }
                        }
                    }
                }
            }
            item {
                Text("Референсы внешности", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Text("Базовый набор. Снимки можно принять даже при предупреждениях о качестве.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(ReferencePlan.standard) { shot ->
                Card(shape = RoundedCornerShape(18.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(shot.title, fontWeight = FontWeight.Medium)
                            Text(shot.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (!shot.required) Text("Дополнительный кадр", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                        }
                        Checkbox(checked = shot.id in accepted, onCheckedChange = { checked ->
                            accepted = if (checked) accepted + shot.id else accepted - shot.id
                        })
                    }
                }
            }
            item {
                Text("Подготовлено: ${accepted.size} из ${ReferencePlan.standard.size}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Следующий этап разработки: съёмка через камеру, локальная проверка качества и сохранение нескольких фотосессий.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    if (value.isNotBlank()) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("$label:", fontWeight = FontWeight.SemiBold)
        Text(value)
    }
}
