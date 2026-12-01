package com.takenakadx.handsfreecards

import com.takenakadx.handsfreecards.review.LanguageDetector
import com.takenakadx.handsfreecards.review.SpeechLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

class LanguageDetectorTest {
    private fun detect(text: String) = LanguageDetector.detect(text)

    @Test
    fun japanese() {
        assertEquals(SpeechLanguage.JAPANESE, detect("鎌倉幕府が開かれた年は？"))
        assertEquals(SpeechLanguage.JAPANESE, detect("りんご"))
        assertEquals(SpeechLanguage.JAPANESE, detect("カタカナ"))
        assertEquals(SpeechLanguage.JAPANESE, detect("ｶﾀｶﾅ"))
        // 漢字だけ
        assertEquals(SpeechLanguage.JAPANESE, detect("徳川家康"))
        // 英字まじりでも、かながあれば日本語
        assertEquals(SpeechLanguage.JAPANESE, detect("TCP の 3 ウェイハンドシェイク"))
    }

    @Test
    fun english() {
        assertEquals(SpeechLanguage.ENGLISH, detect("abandon"))
        assertEquals(SpeechLanguage.ENGLISH, detect("They had to abandon the plan."))
        assertEquals(SpeechLanguage.ENGLISH, detect("ＡＢＣ"))
    }

    @Test
    fun korean() {
        assertEquals(SpeechLanguage.KOREAN, detect("안녕하세요"))
    }

    @Test
    fun numbersOnlyFallBackToJapanese() {
        assertEquals(SpeechLanguage.JAPANESE, detect("1192"))
        assertEquals(SpeechLanguage.JAPANESE, detect(""))
    }

    @Test
    fun explicitChoiceWins() {
        assertEquals(SpeechLanguage.ENGLISH, LanguageDetector.resolve(SpeechLanguage.ENGLISH, "りんご"))
        assertEquals(SpeechLanguage.JAPANESE, LanguageDetector.resolve(SpeechLanguage.AUTO, "りんご"))
    }
}
