package com.ace.undercover

import android.media.AudioManager
import android.media.ToneGenerator

class SoundFx {
    private var tone: ToneGenerator? = null

    private fun gen(): ToneGenerator? {
        if (tone == null) {
            tone = try {
                ToneGenerator(AudioManager.STREAM_MUSIC, 70)
            } catch (e: Exception) {
                null
            }
        }
        return tone
    }

    fun play(type: Int) {
        try {
            gen()?.startTone(type, 140)
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            tone?.release()
        } catch (_: Exception) {
        }
        tone = null
    }
}
