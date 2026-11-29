package com.takenakadx.handsfreecards.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.takenakadx.handsfreecards.anki.Deck
import com.takenakadx.handsfreecards.review.Phase
import com.takenakadx.handsfreecards.review.Settings
import com.takenakadx.handsfreecards.review.SpeechLanguage
import com.takenakadx.handsfreecards.review.UiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Google Play 用のスクリーンショットを、実際の画面部品とサンプルデータで描画する。
 *
 * 撮影: ./gradlew recordRoborazziDebug
 * 出力: docs/store/screenshots/raw/（1440×2560 = 縦 9:16）
 * 通常の ./gradlew test では画像を書き出さない。
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h640dp-xxxhdpi")
class StoreScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val settings = Settings(
        questionLanguage = SpeechLanguage.ENGLISH,
        answerLanguage = SpeechLanguage.JAPANESE,
        volumeKeys = true,
        autoReveal = false,
        confirmGrade = true,
    )

    private val decks = listOf(
        Deck(1, "英単語 TOEIC 800", learnCount = 3, reviewCount = 42, newCount = 10),
        Deck(2, "英熟語", learnCount = 0, reviewCount = 18, newCount = 5),
        Deck(3, "韓国語 基礎", learnCount = 1, reviewCount = 7, newCount = 10),
        Deck(4, "日本史 年号", learnCount = 0, reviewCount = 12, newCount = 0),
        Deck(5, "資格試験 用語", learnCount = 2, reviewCount = 25, newCount = 8),
    )

    private val card = UiState(
        settings = settings,
        question = "abandon",
        answer = "（計画・希望などを）断念する、見捨てる\n\nThey had to abandon the plan.",
        reviewedCount = 12,
    )

    private fun shoot(name: String, content: @Composable () -> Unit) {
        compose.setContent { MaterialTheme { AppFrame { content() } } }
        compose.onRoot().captureRoboImage("../docs/store/screenshots/raw/$name.png")
    }

    @Test
    fun question() = shoot("01_question") {
        ReviewScreen(card.copy(phase = Phase.QUESTION, canUndo = true), onCommand = {})
    }

    @Test
    fun answer() = shoot("02_answer") {
        ReviewScreen(card.copy(phase = Phase.ANSWER, canUndo = true), onCommand = {})
    }

    @Test
    fun home() = shoot("03_home") {
        HomeScreen(
            state = UiState(decks = decks, selectedDeckId = 1, settings = settings),
            onSelectDeck = {}, onReload = {}, onStart = {}, onSettings = {},
            micGranted = false, onRequestMic = {},
        )
    }

    @Test
    fun settings() = shoot("04_settings") {
        HomeScreen(
            state = UiState(decks = decks, selectedDeckId = 1, settings = settings),
            onSelectDeck = {}, onReload = {}, onStart = {}, onSettings = {},
            micGranted = false, onRequestMic = {},
            initialShowSettings = true,
        )
    }
}
