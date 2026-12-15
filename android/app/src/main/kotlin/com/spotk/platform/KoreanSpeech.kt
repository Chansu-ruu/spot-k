package com.spotk.platform

import android.content.Context
import android.speech.tts.TextToSpeech
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import android.media.MediaPlayer
import android.media.PlaybackParams
import org.json.JSONObject

/** Uses the device's installed Korean speech engine and never sends text to an app server. */
class KoreanSpeech @Inject constructor(@param:ApplicationContext private val context: Context) {
    private val preferences = context.getSharedPreferences("spotk-audio", Context.MODE_PRIVATE)
    fun isSlow() = preferences.getBoolean("slow", true)
    fun setSlow(slow: Boolean) { preferences.commitChecked { putBoolean("slow", slow) }; stop() }
    private var ready = false
    private var player: MediaPlayer? = null
    private val recordings by lazy {
        context.assets.open("audio/recordings.json").bufferedReader().use { JSONObject(it.readText()) }
    }
    private val engine = TextToSpeech(context) { status ->
        ready = status == TextToSpeech.SUCCESS
    }

    fun speak(text: String, slow: Boolean = isSlow()): Boolean {
        stop()
        val phrase = text.trim().replace(Regex("\\s+"), " ")
        val recording = recordings.optString(phrase)
        if (recording.isNotBlank()) {
            val clip = MediaPlayer()
            player = clip
            return try {
                context.assets.openFd(recording).use { clip.setDataSource(it.fileDescriptor, it.startOffset, it.length) }
                clip.setOnCompletionListener { if (player === it) { player = null; it.release() } }
                clip.setOnErrorListener { media, _, _ -> if (player === media) { player = null; media.release() }; true }
                clip.prepare()
                clip.playbackParams = PlaybackParams().setSpeed(if (slow) 1f else 1f / .85f).setPitch(1f)
                clip.start()
                true
            } catch (_: Exception) {
                if (player === clip) { player = null; clip.release() }
                false
            }
        }
        if (!ready || engine.setLanguage(Locale.KOREAN) < 0) return false
        engine.voices?.filter { it.locale.language == "ko" && !it.isNetworkConnectionRequired }
            ?.maxByOrNull { voice -> when {
                "sunhi" in voice.name.lowercase() -> 100
                "heami" in voice.name.lowercase() -> 90
                "female" in voice.name.lowercase() -> 80
                else -> 0
            } }?.let { engine.voice = it }
        engine.setSpeechRate(if (slow) .75f else .95f)
        engine.setPitch(1f)
        return engine.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, "spotk-pronunciation") == TextToSpeech.SUCCESS
    }

    fun stop() {
        player?.let { player = null; it.release() }
        engine.stop()
    }

    fun close() {
        stop()
        engine.shutdown()
        ready = false
    }
}
