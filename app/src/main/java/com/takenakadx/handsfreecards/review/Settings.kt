package com.takenakadx.handsfreecards.review

import android.content.Context
import com.takenakadx.handsfreecards.voice.OtherAudio
import java.util.Locale

enum class SpeechLanguage(val label: String, val locale: Locale) {
    /** カードの文字から判定する（[LanguageDetector]）。読み上げ言語の設定でだけ使う */
    AUTO("自動", Locale.JAPAN),
    JAPANESE("日本語", Locale.JAPAN),
    ENGLISH("英語", Locale.US),
    CHINESE("中国語", Locale.SIMPLIFIED_CHINESE),
    KOREAN("韓国語", Locale.KOREA),
    FRENCH("フランス語", Locale.FRANCE),
    GERMAN("ドイツ語", Locale.GERMANY),
    SPANISH("スペイン語", Locale("es", "ES")),
}

data class Settings(
    /** 表面（問題）を読み上げる言語。AUTO ならカードの文字から判定 */
    val questionLanguage: SpeechLanguage = SpeechLanguage.AUTO,
    /** 裏面（答え）を読み上げる言語。AUTO ならカードの文字から判定 */
    val answerLanguage: SpeechLanguage = SpeechLanguage.AUTO,
    /** 学習中は音量ボタンで操作する（上: 答え → 正解 / 下: もう一度） */
    val volumeKeys: Boolean = true,
    /** 画面のボタンに加えて、音声コマンドでも操作する */
    val voiceCommands: Boolean = false,
    /** 音声コマンドを聞き取る言語 */
    val commandLanguage: SpeechLanguage = SpeechLanguage.JAPANESE,
    val speechRate: Float = 1.0f,
    /** 読み上げの音量（メディアの音量に対する割合） */
    val speechVolume: Float = 1.0f,
    /** 読み上げ中、音楽など他のアプリの音をどうするか */
    val otherAudio: OtherAudio = OtherAudio.DUCK,
    /** 問題を読み上げた後、一定時間操作がなければ自動で答えを読み上げる */
    val autoReveal: Boolean = false,
    /** 自動で答えを出すまでの秒数 */
    val thinkSeconds: Int = 8,
    /** 評価を聞き取ったら「正解」などと復唱する */
    val confirmGrade: Boolean = true,
)

class SettingsStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun load(): Settings {
        migrate()
        val d = Settings()
        return Settings(
            questionLanguage = lang("questionLanguage", d.questionLanguage),
            answerLanguage = lang("answerLanguage", d.answerLanguage),
            volumeKeys = prefs.getBoolean("volumeKeys", d.volumeKeys),
            voiceCommands = prefs.getBoolean("voiceCommands", d.voiceCommands),
            commandLanguage = lang("commandLanguage", d.commandLanguage),
            speechRate = prefs.getFloat("speechRate", d.speechRate),
            speechVolume = prefs.getFloat("speechVolume", d.speechVolume),
            otherAudio = prefs.getString("otherAudio", null)
                ?.let { name -> OtherAudio.entries.firstOrNull { it.name == name } }
                ?: d.otherAudio,
            autoReveal = prefs.getBoolean("autoReveal", d.autoReveal),
            thinkSeconds = prefs.getInt("thinkSeconds", d.thinkSeconds),
            confirmGrade = prefs.getBoolean("confirmGrade", d.confirmGrade),
        )
    }

    fun save(s: Settings) {
        prefs.edit()
            .putString("questionLanguage", s.questionLanguage.name)
            .putString("answerLanguage", s.answerLanguage.name)
            .putBoolean("volumeKeys", s.volumeKeys)
            .putBoolean("voiceCommands", s.voiceCommands)
            .putString("commandLanguage", s.commandLanguage.name)
            .putFloat("speechRate", s.speechRate)
            .putFloat("speechVolume", s.speechVolume)
            .putString("otherAudio", s.otherAudio.name)
            .putBoolean("autoReveal", s.autoReveal)
            .putInt("thinkSeconds", s.thinkSeconds)
            .putBoolean("confirmGrade", s.confirmGrade)
            .apply()
    }

    /**
     * 以前は問題 = 英語 / 答え = 日本語 が初期値で、日本語のデッキが英語で読まれていた。
     * 読み上げ言語に「自動」を追加したので、保存済みの設定も一度だけ「自動」に切り替える。
     */
    private fun migrate() {
        if (prefs.getInt("version", 1) >= 2) return
        prefs.edit()
            .putString("questionLanguage", SpeechLanguage.AUTO.name)
            .putString("answerLanguage", SpeechLanguage.AUTO.name)
            .putInt("version", 2)
            .apply()
    }

    var lastDeckId: Long
        get() = prefs.getLong("lastDeckId", -1L)
        set(value) = prefs.edit().putLong("lastDeckId", value).apply()

    private fun lang(key: String, default: SpeechLanguage): SpeechLanguage =
        prefs.getString(key, null)
            ?.let { name -> SpeechLanguage.entries.firstOrNull { it.name == name } }
            ?: default
}
