package com.smakolyky.util

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper

object AlarmPlayer {
    // STREAM_ALARM, а не мультимедіа: сигнал таймера має бути чутним, навіть якщо звук медіа вимкнено
    fun beep() {
        runCatching {
            val generator = ToneGenerator(AudioManager.STREAM_ALARM, 100)
            generator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 1500)
            Handler(Looper.getMainLooper()).postDelayed({ generator.release() }, 2000)
        }
    }
}
