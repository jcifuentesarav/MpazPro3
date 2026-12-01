package com.mpazpro3.app.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class AudioApoyoHelper(context: Context) {

    private var tts: TextToSpeech? = null
    private var listo = false

    private val _reproduciendo = MutableStateFlow(false)
    val reproduciendo: StateFlow<Boolean> = _reproduciendo.asStateFlow()

    private val _disponible = MutableStateFlow(true)
    val disponible: StateFlow<Boolean> = _disponible.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val localeEs = Locale.forLanguageTag("es-CL")
                val resultado = tts?.setLanguage(localeEs)
                if (resultado == TextToSpeech.LANG_MISSING_DATA || resultado == TextToSpeech.LANG_NOT_SUPPORTED) {
                    val fallback = tts?.setLanguage(Locale.forLanguageTag("es-ES"))
                    listo = fallback != TextToSpeech.LANG_MISSING_DATA && fallback != TextToSpeech.LANG_NOT_SUPPORTED
                    if (!listo) {
                        val defaultRes = tts?.setLanguage(Locale.getDefault())
                        listo = defaultRes != TextToSpeech.LANG_MISSING_DATA && defaultRes != TextToSpeech.LANG_NOT_SUPPORTED
                    }
                } else {
                    listo = true
                }
                _disponible.value = listo
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _reproduciendo.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _reproduciendo.value = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _reproduciendo.value = false
                    }
                })
            } else {
                listo = false
                _disponible.value = false
            }
        }
    }

    fun reproducir(texto: String): Boolean {
        val engine = tts ?: return false
        if (!listo) return false
        _reproduciendo.value = true
        val res = engine.speak(texto, TextToSpeech.QUEUE_FLUSH, null, "mpazpro3_audio_apoyo")
        if (res != TextToSpeech.SUCCESS) {
            _reproduciendo.value = false
            return false
        }
        return true
    }

    fun detener() {
        tts?.stop()
        _reproduciendo.value = false
    }

    fun liberar() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        listo = false
        _reproduciendo.value = false
    }
}
