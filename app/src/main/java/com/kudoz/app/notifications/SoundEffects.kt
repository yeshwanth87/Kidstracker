package com.kudoz.app.notifications

import android.media.AudioManager
import android.media.ToneGenerator
import kotlin.concurrent.thread

object SoundEffects {

    fun playCelebrationChime(enabled: Boolean) {
        if (!enabled) return
        thread(start = true, isDaemon = true, name = "KudozChime") {
            var toneGen: ToneGenerator? = null
            runCatching {
                toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 65)
                toneGen?.startTone(ToneGenerator.TONE_PROP_ACK, 180)
                Thread.sleep(190)
                toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP2, 240)
                Thread.sleep(260)
            }
            runCatching { toneGen?.release() }
        }
    }
}
