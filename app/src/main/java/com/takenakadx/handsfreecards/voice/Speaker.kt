package com.takenakadx.handsfreecards.voice

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.resume

/** 読み上げ中、音楽など他のアプリの音をどうするか */
enum class OtherAudio(val label: String) {
    KEEP("そのまま"),
    DUCK("小さくする"),
    PAUSE("一時停止"),
}

/** TextToSpeech を suspend 関数で扱えるようにしたラッパー。 */
class Speaker(context: Context) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(AudioManager::class.java)

    // カーナビの案内音声と同じ扱いにして、音楽の上に読み上げを重ねる
    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    /** 今持っているオーディオフォーカス（他のアプリの音を下げている／止めている間だけ） */
    private var focus: AudioFocusRequest? = null
    private var focusMode: OtherAudio? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val releaseFocus = Runnable { abandonFocus() }
    private var tts: TextToSpeech? = null
    private val pending = ConcurrentHashMap<String, CancellableContinuation<Unit>>()
    private val ids = AtomicLong()

    suspend fun init(): Boolean {
        if (tts != null) return true
        return suspendCancellableCoroutine { cont ->
            var engine: TextToSpeech? = null
            engine = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    engine!!.setOnUtteranceProgressListener(listener)
                    engine!!.setAudioAttributes(attributes)
                    tts = engine
                    cont.resume(true)
                } else {
                    engine?.shutdown()
                    cont.resume(false)
                }
            }
        }
    }

    fun isLanguageAvailable(locale: Locale): Boolean =
        (tts?.isLanguageAvailable(locale) ?: TextToSpeech.LANG_NOT_SUPPORTED) >= TextToSpeech.LANG_AVAILABLE

    /**
     * 読み上げが終わるまで待つ。キャンセルされると読み上げも止める。
     *
     * @param volume 読み上げの音量（0.0〜1.0。メディアの音量に対する割合）
     * @param otherAudio 読み上げ中、音楽など他のアプリの音をどうするか
     */
    suspend fun speak(
        text: String,
        locale: Locale,
        rate: Float = 1.0f,
        volume: Float = 1.0f,
        otherAudio: OtherAudio = OtherAudio.DUCK,
    ) {
        val engine = tts ?: return
        if (text.isBlank()) return
        val id = "utt-${ids.incrementAndGet()}"
        acquireFocus(otherAudio)
        try {
            suspendCancellableCoroutine { cont ->
                pending[id] = cont
                cont.invokeOnCancellation {
                    pending.remove(id)
                    engine.stop()
                }
                engine.language = locale
                engine.setSpeechRate(rate)
                val params = Bundle().apply {
                    putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume.coerceIn(0f, 1f))
                }
                val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, id)
                if (result != TextToSpeech.SUCCESS) {
                    pending.remove(id)?.resume(Unit)
                }
            }
        } finally {
            // 問題→答えのように続けて読み上げるとき、音楽の音量が上下しないよう少し待ってから戻す
            mainHandler.removeCallbacks(releaseFocus)
            mainHandler.postDelayed(releaseFocus, FOCUS_RELEASE_DELAY_MS)
        }
    }

    private fun acquireFocus(mode: OtherAudio) {
        mainHandler.removeCallbacks(releaseFocus)
        if (mode == focusMode && focus != null) return
        abandonFocus()
        val gain = when (mode) {
            OtherAudio.KEEP -> return
            OtherAudio.DUCK -> AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
            OtherAudio.PAUSE -> AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
        }
        val request = AudioFocusRequest.Builder(gain)
            .setAudioAttributes(attributes)
            .setOnAudioFocusChangeListener { }
            .build()
        audioManager.requestAudioFocus(request)
        focus = request
        focusMode = mode
    }

    private fun abandonFocus() {
        focus?.let { audioManager.abandonAudioFocusRequest(it) }
        focus = null
        focusMode = null
    }

    fun stop() {
        tts?.stop()
        pending.keys.toList().forEach { pending.remove(it)?.resume(Unit) }
    }

    fun shutdown() {
        stop()
        mainHandler.removeCallbacks(releaseFocus)
        abandonFocus()
        tts?.shutdown()
        tts = null
    }

    private val listener = object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String) = Unit
        override fun onDone(utteranceId: String) {
            pending.remove(utteranceId)?.resume(Unit)
        }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String) {
            pending.remove(utteranceId)?.resume(Unit)
        }

        override fun onError(utteranceId: String, errorCode: Int) {
            pending.remove(utteranceId)?.resume(Unit)
        }

        override fun onStop(utteranceId: String, interrupted: Boolean) {
            pending.remove(utteranceId)?.resume(Unit)
        }
    }

    private companion object {
        /** 読み上げが終わってから、他のアプリの音を元に戻すまでの時間 */
        const val FOCUS_RELEASE_DELAY_MS = 1_500L
    }
}
