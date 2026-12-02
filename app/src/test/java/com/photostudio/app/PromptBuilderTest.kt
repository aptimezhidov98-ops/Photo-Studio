package com.photostudio.app

import org.junit.Assert.assertTrue
import org.junit.Test

class PromptBuilderTest {
    @Test fun recognizesProfessionalWardrobeAndMood() {
        val brief = LocalPromptParser.analyze("Нужны деловые фотографии в костюме, часть с улыбкой, часть уверенные и необычные")
        assertTrue(brief.style.contains("деловой"))
        assertTrue(brief.wardrobe.contains("костюм"))
        assertTrue(brief.mood.contains("улыб"))
        assertTrue(brief.mood.contains("уверенный"))
        assertTrue(brief.variety.contains("нестандартных"))
    }

    @Test fun promptDelegatesFinalPoseSelectionToExternalModel() {
        val prompt = PromptBrief(purpose = "для работы").toPrompt()
        assertTrue(prompt.contains("самостоятельно подбирай подходящие позы"))
        assertTrue(prompt.contains("Сохрани узнаваемую идентичность"))
    }
}
