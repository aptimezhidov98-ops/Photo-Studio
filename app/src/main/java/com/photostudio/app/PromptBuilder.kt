package com.photostudio.app

data class PromptBrief(
    val purpose: String = "",
    val profession: String = "",
    val style: String = "",
    val wardrobe: String = "",
    val mood: String = "",
    val variety: String = "",
    val extras: String = ""
) {
    fun toPrompt(): String = buildString {
        appendLine("ПРОФЕССИОНАЛЬНАЯ ФОТОСЕССИЯ")
        appendLine("Назначение: ${purpose.ifBlank { "универсальные профессиональные фотографии" }}.")
        if (profession.isNotBlank()) appendLine("Профессиональный контекст: $profession.")
        if (style.isNotBlank()) appendLine("Стиль: $style.")
        if (wardrobe.isNotBlank()) appendLine("Одежда и образы: $wardrobe.")
        if (mood.isNotBlank()) appendLine("Настроение и выражение лица: $mood.")
        if (variety.isNotBlank()) appendLine("Разнообразие кадров: $variety.")
        if (extras.isNotBlank()) appendLine("Дополнительные пожелания: $extras.")
        appendLine()
        appendLine("ИНСТРУКЦИИ ПО РЕФЕРЕНСАМ")
        appendLine("Используй приложенные фотографии исключительно как достоверные референсы личности.")
        appendLine("Сохрани узнаваемую идентичность, черты лица, возрастное впечатление, естественную текстуру кожи, цвет глаз, причёску и индивидуальные особенности.")
        appendLine("Сохрани реальные пропорции тела и телосложение. Не идеализируй и не изменяй внешность.")
        appendLine("Не копируй позу исходного референса автоматически: самостоятельно подбирай подходящие позы, жесты, ракурсы и композиции под каждый кадр и его назначение.")
        appendLine("Создай визуально разнообразную серию: меняй крупность, угол камеры, положение корпуса, выражение лица и композицию, сохраняя единый профессиональный уровень.")
        appendLine("Каждый кадр должен выглядеть как отдельная качественная фотография, а не вариация одного и того же снимка.")
        appendLine("Избегай анатомических ошибок, деформаций кистей и лица, искусственной кожи, случайных надписей, логотипов и водяных знаков.")
        appendLine("Если требования к образам различаются, создай отдельные группы кадров для каждого образа.")
    }
}

object LocalPromptParser {
    private val dictionary = mapOf(
        "делов" to "деловой профессиональный стиль",
        "офис" to "офисный / корпоративный контекст",
        "врач" to "медицинский профессиональный контекст",
        "медицин" to "медицинский профессиональный контекст",
        "халат" to "белый медицинский халат",
        "костюм" to "деловой костюм",
        "улыб" to "естественная доброжелательная улыбка",
        "уверен" to "уверенный, собранный образ",
        "серьёз" to "сдержанное серьёзное выражение лица",
        "необыч" to "несколько выразительных, нестандартных композиций",
        "соцсет" to "портреты для социальных сетей",
        "резюме" to "деловые портреты для резюме и профессиональных профилей",
        "полный рост" to "кадры в полный рост",
        "по пояс" to "портреты по пояс"
    )

    fun analyze(text: String): PromptBrief {
        val lower = text.lowercase()
        fun hits(keys: List<String>) = dictionary.filterKeys { key -> keys.any { key in lower } }.values.distinct().joinToString("; ")
        val purpose = when {
            "резюме" in lower || "работ" in lower || "профил" in lower -> "для работы и профессионального представления"
            "соцсет" in lower -> "для социальных сетей"
            else -> ""
        }
        val wardrobe = hits(listOf("костюм", "халат"))
        val mood = hits(listOf("улыб", "уверен", "серьёз"))
        val style = hits(listOf("делов", "офис", "врач", "медицин"))
        val variety = hits(listOf("необыч", "разнообраз", "несколько", "разн"))
        val extras = if (lower.contains("на улице") || lower.contains("офис")) text else ""
        return PromptBrief(purpose = purpose, style = style, wardrobe = wardrobe, mood = mood, variety = variety, extras = extras)
    }

    fun clarificationNeeded(text: String): Boolean =
        text.trim().length < 12 || listOf("что-нибудь", "как-нибудь", "красиво").any { it in text.lowercase() }
}
