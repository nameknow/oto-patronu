package com.otopatronu.engine

import android.media.AudioManager
import android.media.ToneGenerator
import com.otopatronu.data.SoundEvent

class SoundEffectPlayer {
    private var toneGenerator: ToneGenerator? = null

    fun play(event: SoundEvent) {
        try {
            val gen = toneGenerator ?: ToneGenerator(AudioManager.STREAM_SYSTEM, 55).also {
                toneGenerator = it
            }
            val (tone, durationMs) = when (event) {
                SoundEvent.CLICK -> ToneGenerator.TONE_PROP_BEEP to 45
                SoundEvent.DEAL_SUCCESS -> ToneGenerator.TONE_PROP_ACK to 120
                SoundEvent.INSPECTION_ALERT -> ToneGenerator.TONE_PROP_PROMPT to 110
                SoundEvent.ERROR -> ToneGenerator.TONE_PROP_NACK to 130
            }
            gen.startTone(tone, durationMs)
        } catch (_: Exception) {
            // Audio hardware unavailable in headless/muted environments
        }
    }

    fun release() {
        try {
            toneGenerator?.release()
        } catch (_: Exception) {
            // Ignore release errors during Activity teardown
        }
        toneGenerator = null
    }
}
