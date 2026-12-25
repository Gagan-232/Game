package com.example.game.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class SfxType {
    ARROW, MORTAR, ARCANE, FROST, STORM, ALCHEMIST,
    BUILD, UPGRADE, SELL, GOLD, HIT_CRIT, WAVE_HORN,
    BOSS_ROAR, SPELL_METEOR, SPELL_FREEZE, HERO_SKILL,
    LEAK, VICTORY, DEFEAT, BUTTON
}

class AudioHapticsEngine(context: Context) {
    private val appContext = context.applicationContext
    private val executor = Executors.newSingleThreadExecutor()
    private val sampleRate = 22050

    @Volatile var sfxEnabled: Boolean = true
    @Volatile var musicEnabled: Boolean = true
    @Volatile var hapticsEnabled: Boolean = true

    private val vibrator: Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val mgr = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            mgr?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (_: Exception) {
        null
    }

    private var lastShotSoundMs = 0L

    fun playSfx(type: SfxType, pitchVariance: Float = 0.08f) {
        if (!sfxEnabled) return
        val now = System.currentTimeMillis()
        // Rate-limit frequent weapon SFX so dense battles stay crisp on mobile speakers
        val isRapid = type in setOf(SfxType.ARROW, SfxType.ARCANE, SfxType.FROST, SfxType.STORM, SfxType.ALCHEMIST, SfxType.GOLD)
        if (isRapid && now - lastShotSoundMs < 55L) return
        if (isRapid) lastShotSoundMs = now

        val pitch = 1f + (Random.nextFloat() * 2f - 1f) * pitchVariance
        executor.execute {
            try {
                val pcm = synthesize(type, pitch)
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
                val sleepMs = (pcm.size * 1000L / sampleRate) + 25L
                Thread.sleep(sleepMs.coerceAtMost(700L))
                track.stop()
                track.release()
            } catch (_: Exception) {
                // Fail silently on emulators or restricted audio devices
            }
        }
    }

    fun vibrateLight() = vibrate(18L, 70)
    fun vibrateMedium() = vibrate(35L, 140)
    fun vibrateHeavy() = vibrate(65L, 220)

    private fun vibrate(durationMs: Long, amplitude: Int) {
        if (!hapticsEnabled) return
        try {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(durationMs)
            }
        } catch (_: Exception) {
            // Safe no-op if unavailable
        }
    }

    private fun synthesize(type: SfxType, pitch: Float): ShortArray {
        return when (type) {
            SfxType.ARROW -> toneSweep(760f * pitch, 290f * pitch, 0.07f, 0.22f, wave = 1)
            SfxType.MORTAR -> noiseBurst(0.16f, 0.36f, lowpass = 0.2f)
            SfxType.ARCANE -> toneSweep(520f * pitch, 980f * pitch, 0.09f, 0.2f, wave = 0)
            SfxType.FROST -> toneSweep(1380f * pitch, 920f * pitch, 0.11f, 0.18f, wave = 0)
            SfxType.STORM -> noiseBurst(0.11f, 0.24f, lowpass = 0.65f)
            SfxType.ALCHEMIST -> toneSweep(240f * pitch, 420f * pitch, 0.09f, 0.22f, wave = 1)
            SfxType.BUILD -> chord(floatArrayOf(262f, 330f, 392f), 0.16f, 0.26f)
            SfxType.UPGRADE -> chord(floatArrayOf(330f, 440f, 554f, 659f), 0.22f, 0.28f)
            SfxType.SELL -> toneSweep(680f, 980f, 0.11f, 0.22f, wave = 0)
            SfxType.GOLD -> toneSweep(920f * pitch, 1280f * pitch, 0.06f, 0.15f, wave = 0)
            SfxType.HIT_CRIT -> toneSweep(340f * pitch, 160f * pitch, 0.08f, 0.24f, wave = 1)
            SfxType.WAVE_HORN -> chord(floatArrayOf(196f, 294f), 0.36f, 0.28f)
            SfxType.BOSS_ROAR -> toneSweep(140f, 62f, 0.48f, 0.42f, wave = 2)
            SfxType.SPELL_METEOR -> noiseBurst(0.35f, 0.45f, lowpass = 0.14f)
            SfxType.SPELL_FREEZE -> chord(floatArrayOf(880f, 1174f, 1568f), 0.28f, 0.22f)
            SfxType.HERO_SKILL -> chord(floatArrayOf(294f, 440f, 587f), 0.28f, 0.32f)
            SfxType.LEAK -> toneSweep(220f, 115f, 0.22f, 0.32f, wave = 2)
            SfxType.VICTORY -> chord(floatArrayOf(392f, 494f, 587f, 784f), 0.46f, 0.30f)
            SfxType.DEFEAT -> toneSweep(260f, 110f, 0.44f, 0.32f, wave = 1)
            SfxType.BUTTON -> toneSweep(560f, 690f, 0.045f, 0.14f, wave = 0)
        }
    }

    private fun toneSweep(startHz: Float, endHz: Float, durationSec: Float, vol: Float, wave: Int): ShortArray {
        val len = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(len)
        var phase = 0.0
        for (i in 0 until len) {
            val t = i.toFloat() / len
            val hz = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * hz / sampleRate
            val env = exp(-t * 4.5f)
            val s = when (wave) {
                0 -> sin(phase)
                1 -> (2.0 / PI) * kotlin.math.asin(sin(phase))
                else -> if (sin(phase) >= 0) 0.7 else -0.7
            }
            out[i] = (s * env * vol * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun chord(freqs: FloatArray, durationSec: Float, vol: Float): ShortArray {
        val len = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(len)
        for (i in 0 until len) {
            val t = i.toFloat() / len
            val env = (1f - t) * exp(-t * 2.1f)
            var sum = 0.0
            for (f in freqs) {
                sum += sin(2.0 * PI * f * i / sampleRate)
            }
            val s = sum / freqs.size
            out[i] = (s * env * vol * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun noiseBurst(durationSec: Float, vol: Float, lowpass: Float): ShortArray {
        val len = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(len)
        var last = 0f
        for (i in 0 until len) {
            val t = i.toFloat() / len
            val raw = Random.nextFloat() * 2f - 1f
            last += (raw - last) * lowpass
            val env = exp(-t * 4.2f)
            out[i] = (last * env * vol * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    fun release() {
        executor.shutdownNow()
    }
}
