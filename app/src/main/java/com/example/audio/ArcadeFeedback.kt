package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

enum class SoundFx {
    TAP,
    SCORE,
    MATCH,
    BOUNCE,
    LASER,
    HIT,
    FLIP,
    WIN,
    GAME_OVER,
    NEW_BEST,
    ERROR
}

enum class HapticType {
    TICK,
    CLICK,
    MEDIUM,
    HEAVY,
    SUCCESS,
    ERROR
}

class ArcadeFeedback(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var hapticsEnabled: Boolean = true

    private val vibrator: Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (_: Exception) {
        null
    }

    fun play(fx: SoundFx, haptic: HapticType? = defaultHaptic(fx)) {
        if (soundEnabled) {
            scope.launch { playToneSequence(fx) }
        }
        if (haptic != null) {
            vibrate(haptic)
        }
    }

    fun tap() = play(SoundFx.TAP, HapticType.TICK)
    fun score() = play(SoundFx.SCORE, HapticType.CLICK)
    fun match() = play(SoundFx.MATCH, HapticType.MEDIUM)
    fun bounce() = play(SoundFx.BOUNCE, HapticType.TICK)
    fun laser() = play(SoundFx.LASER, HapticType.TICK)
    fun hit() = play(SoundFx.HIT, HapticType.MEDIUM)
    fun flip() = play(SoundFx.FLIP, HapticType.TICK)
    fun error() = play(SoundFx.ERROR, HapticType.ERROR)
    fun win() = play(SoundFx.WIN, HapticType.SUCCESS)
    fun gameOver() = play(SoundFx.GAME_OVER, HapticType.HEAVY)
    fun newBest() = play(SoundFx.NEW_BEST, HapticType.SUCCESS)

    fun vibrate(type: HapticType) {
        if (!hapticsEnabled) return
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = when (type) {
                    HapticType.TICK -> VibrationEffect.createOneShot(14, 70)
                    HapticType.CLICK -> VibrationEffect.createOneShot(24, 130)
                    HapticType.MEDIUM -> VibrationEffect.createOneShot(38, 190)
                    HapticType.HEAVY -> VibrationEffect.createOneShot(75, 255)
                    HapticType.SUCCESS -> VibrationEffect.createWaveform(longArrayOf(0, 28, 45, 50), -1)
                    HapticType.ERROR -> VibrationEffect.createWaveform(longArrayOf(0, 40, 35, 60), -1)
                }
                vib.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(
                    when (type) {
                        HapticType.TICK -> 14L
                        HapticType.CLICK -> 24L
                        HapticType.MEDIUM -> 38L
                        HapticType.HEAVY -> 75L
                        HapticType.SUCCESS -> 60L
                        HapticType.ERROR -> 90L
                    }
                )
            }
        } catch (_: Exception) {
            // Safely ignore on devices without vibration support
        }
    }

    private fun defaultHaptic(fx: SoundFx): HapticType? = when (fx) {
        SoundFx.TAP, SoundFx.BOUNCE, SoundFx.FLIP, SoundFx.LASER -> HapticType.TICK
        SoundFx.SCORE -> HapticType.CLICK
        SoundFx.MATCH, SoundFx.HIT -> HapticType.MEDIUM
        SoundFx.WIN, SoundFx.NEW_BEST -> HapticType.SUCCESS
        SoundFx.GAME_OVER -> HapticType.HEAVY
        SoundFx.ERROR -> HapticType.ERROR
    }

    private fun playToneSequence(fx: SoundFx) {
        val sampleRate = 22050
        val segments: List<Triple<Double, Double, Int>> = when (fx) {
            SoundFx.TAP -> listOf(Triple(520.0, 680.0, 35))
            SoundFx.SCORE -> listOf(Triple(587.0, 880.0, 60), Triple(880.0, 1046.0, 70))
            SoundFx.MATCH -> listOf(Triple(440.0, 660.0, 55), Triple(660.0, 990.0, 80))
            SoundFx.BOUNCE -> listOf(Triple(280.0, 440.0, 40))
            SoundFx.LASER -> listOf(Triple(1100.0, 260.0, 65))
            SoundFx.HIT -> listOf(Triple(180.0, 90.0, 85))
            SoundFx.FLIP -> listOf(Triple(380.0, 560.0, 38))
            SoundFx.ERROR -> listOf(Triple(220.0, 160.0, 90), Triple(160.0, 130.0, 100))
            SoundFx.GAME_OVER -> listOf(
                Triple(360.0, 280.0, 110),
                Triple(260.0, 180.0, 130),
                Triple(170.0, 100.0, 200)
            )
            SoundFx.WIN -> listOf(
                Triple(523.0, 523.0, 80),
                Triple(659.0, 659.0, 80),
                Triple(784.0, 784.0, 90),
                Triple(1046.0, 1046.0, 180)
            )
            SoundFx.NEW_BEST -> listOf(
                Triple(587.0, 587.0, 75),
                Triple(784.0, 784.0, 75),
                Triple(988.0, 988.0, 85),
                Triple(1175.0, 1318.0, 220)
            )
        }
        try {
            val totalSamples = segments.sumOf { (sampleRate * it.third) / 1000 }
            if (totalSamples <= 0) return
            val pcm = ShortArray(totalSamples)
            var idx = 0
            var phase = 0.0
            for ((startFreq, endFreq, ms) in segments) {
                val count = (sampleRate * ms) / 1000
                for (i in 0 until count) {
                    val t = i.toFloat() / count.coerceAtLeast(1)
                    val freq = startFreq + (endFreq - startFreq) * t
                    phase += 2.0 * PI * freq / sampleRate
                    val env = when {
                        t < 0.08f -> t / 0.08f
                        t > 0.72f -> (1f - t) / 0.28f
                        else -> 1f
                    }
                    val wave = sin(phase) * 0.68 + sin(phase * 2.0) * 0.12
                    val sample = (wave * env * 0.28 * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    pcm[idx++] = sample.toShort()
                }
            }
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            val durationMs = segments.sumOf { it.third }.toLong() + 120L
            Thread.sleep(durationMs)
            track.stop()
            track.release()
        } catch (_: Exception) {
            // AudioTrack may be unavailable in headless test environments
        }
    }
}
