package com.niooshablue.rostam

import android.media.AudioManager as SystemAudioManager
import android.media.ToneGenerator
import kotlin.concurrent.thread

class AudioManager {
    private val tone: ToneGenerator? = try {
        ToneGenerator(SystemAudioManager.STREAM_MUSIC, 70)
    } catch (e: Exception) {
        null
    }

    fun jump() = beep(ToneGenerator.TONE_PROP_BEEP, 120)
    fun coin() = beep(ToneGenerator.TONE_PROP_ACK, 150)
    fun attack() = beep(ToneGenerator.TONE_CDMA_PIP, 100)
    fun hurt() = beep(ToneGenerator.TONE_PROP_NACK, 250)
    fun treasure() = beep(ToneGenerator.TONE_CDMA_CONFIRM, 250)
    fun enemyDefeat() = beep(ToneGenerator.TONE_PROP_BEEP2, 180)

    fun victory() {
        thread {
            beep(ToneGenerator.TONE_PROP_BEEP2, 150)
            Thread.sleep(180)
            beep(ToneGenerator.TONE_PROP_ACK, 150)
            Thread.sleep(180)
            beep(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 400)
        }
    }

    fun gameOver() {
        thread {
            beep(ToneGenerator.TONE_PROP_NACK, 300)
            Thread.sleep(350)
            beep(ToneGenerator.TONE_SUP_ERROR, 400)
        }
    }

    private fun beep(t: Int, ms: Int) {
        try {
            tone?.startTone(t, ms)
        } catch (e: Exception) {
        }
    }

    fun release() {
        try {
            tone?.release()
        } catch (e: Exception) {
        }
    }
}
