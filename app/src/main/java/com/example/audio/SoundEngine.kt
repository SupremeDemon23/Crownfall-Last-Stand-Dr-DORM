package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.AudioStingKind
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Thread-safe, zero-copyright procedural synthesizer using Android AudioTrack.
 * - Caps concurrent SFX tracks to prevent AudioFlinger exhaustion under rapid taps.
 * - Tears down music tracks strictly off the main thread to avoid UI stalls/crashes.
 * - Builds PCM arrays directly without Short autoboxing for low GC overhead.
 */
class SoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sfxLimiter = Semaphore(permits = 4)
    private val musicLock = Any()

    @Volatile
    private var musicJob: Job? = null

    @Volatile
    private var activeMusicTrack: AudioTrack? = null

    @Volatile
    private var pausedByLifecycle: Boolean = false

    @Volatile
    var sfxEnabled: Boolean = true

    @Volatile
    var musicEnabled: Boolean = true
        set(value) {
            field = value
            if (!value) {
                stopMusic()
            }
        }

    private val sampleRate = 22050

    fun playSelect() = playIfEnabled {
        concat(
            synthWave(420.0, 680.0, 55, Wave.SQUARE, 0.20),
            synthWave(680.0, 820.0, 45, Wave.TRIANGLE, 0.16)
        )
    }

    fun playAttack() = playIfEnabled {
        val punch = synthWave(185.0, 48.0, 140, Wave.SAWTOOTH, 0.35, decay = 8.0)
        val crunch = synthNoise(95, 0.26, decay = 14.0)
        mix(punch, crunch)
    }

    fun playCrit() = playIfEnabled {
        val slam = synthWave(240.0, 42.0, 180, Wave.SQUARE, 0.36, decay = 7.0)
        val burst = synthNoise(130, 0.30, decay = 10.0)
        val ring = concat(
            synthWave(587.33, 587.33, 55, Wave.TRIANGLE, 0.24, decay = 5.0),
            synthWave(880.0, 1174.66, 140, Wave.TRIANGLE, 0.26, decay = 6.0)
        )
        mix(mix(slam, burst), ring)
    }

    fun playDefend() = playIfEnabled {
        val low = synthWave(310.0, 290.0, 220, Wave.TRIANGLE, 0.26, decay = 6.0)
        val high = synthWave(740.0, 725.0, 260, Wave.SINE, 0.22, decay = 5.5)
        val overtone = synthWave(1180.0, 1140.0, 180, Wave.SINE, 0.14, decay = 8.0)
        mix(mix(low, high), overtone)
    }

    fun playItem() = playIfEnabled {
        concat(
            synthWave(523.25, 659.25, 90, Wave.TRIANGLE, 0.24, decay = 4.0),
            synthWave(659.25, 987.77, 140, Wave.SINE, 0.26, decay = 4.5)
        )
    }

    fun playLevelUp() = playIfEnabled {
        concat(
            synthWave(440.0, 440.0, 80, Wave.TRIANGLE, 0.26, decay = 3.0),
            synthWave(554.37, 554.37, 80, Wave.TRIANGLE, 0.28, decay = 3.0),
            synthWave(659.25, 659.25, 90, Wave.TRIANGLE, 0.30, decay = 3.0),
            synthWave(880.0, 1174.66, 260, Wave.SINE, 0.30, decay = 2.6)
        )
    }

    fun playShieldCast() = playIfEnabled {
        val hum = synthWave(160.0, 520.0, 240, Wave.TRIANGLE, 0.25, decay = 3.0)
        val shimmer = synthWave(640.0, 1040.0, 260, Wave.SINE, 0.20, decay = 4.0)
        mix(hum, shimmer)
    }

    fun playShieldBreak() = playIfEnabled {
        val crack = synthNoise(170, 0.34, decay = 9.0)
        val drop = concat(
            synthWave(1320.0, 880.0, 60, Wave.SQUARE, 0.24, decay = 8.0),
            synthWave(880.0, 420.0, 110, Wave.SAWTOOTH, 0.26, decay = 6.0),
            synthWave(420.0, 140.0, 160, Wave.SQUARE, 0.22, decay = 7.0)
        )
        mix(crack, drop)
    }

    fun playSpecial() = playIfEnabled {
        val charge = synthWave(180.0, 920.0, 170, Wave.SAWTOOTH, 0.26, decay = 1.5)
        val boomLow = synthWave(210.0, 38.0, 280, Wave.SAWTOOTH, 0.42, decay = 5.5)
        val boomNoise = synthNoise(240, 0.34, decay = 7.5)
        val sparkle = synthWave(784.0, 1568.0, 220, Wave.TRIANGLE, 0.22, decay = 5.0)
        concat(charge, mix(mix(boomLow, boomNoise), sparkle))
    }

    fun playBossAttack() = playIfEnabled {
        val growl = synthWave(135.0, 52.0, 210, Wave.SQUARE, 0.34, decay = 5.5)
        val noise = synthNoise(150, 0.28, decay = 9.0)
        mix(growl, noise)
    }

    fun playPhaseHorn() = playIfEnabled {
        val note1 = synthWave(98.0, 98.0, 520, Wave.SAWTOOTH, 0.20, decay = 2.2)
        val note2 = synthWave(116.54, 116.54, 520, Wave.SAWTOOTH, 0.16, decay = 2.2)
        val note3 = synthWave(146.83, 146.83, 520, Wave.SAWTOOTH, 0.14, decay = 2.2)
        val sub = synthWave(49.0, 46.0, 540, Wave.SINE, 0.28, decay = 2.0)
        mix(mix(note1, note2), mix(note3, sub))
    }

    fun playVictory() = playIfEnabled {
        concat(
            synthWave(392.0, 392.0, 110, Wave.TRIANGLE, 0.28, decay = 3.5),
            synthWave(523.25, 523.25, 110, Wave.TRIANGLE, 0.30, decay = 3.5),
            synthWave(659.25, 659.25, 120, Wave.TRIANGLE, 0.32, decay = 3.2),
            synthWave(783.99, 783.99, 320, Wave.TRIANGLE, 0.34, decay = 2.4)
        )
    }

    fun playDefeat() = playIfEnabled {
        concat(
            synthWave(261.63, 246.94, 180, Wave.SAWTOOTH, 0.24, decay = 3.0),
            synthWave(220.0, 207.65, 190, Wave.SAWTOOTH, 0.24, decay = 3.0),
            synthWave(174.61, 130.81, 420, Wave.SAWTOOTH, 0.26, decay = 2.4)
        )
    }

    fun playSting(kind: AudioStingKind) = playIfEnabled {
        when (kind) {
            AudioStingKind.SMUG_CHIME -> concat(
                synthWave(659.25, 783.99, 75, Wave.TRIANGLE, 0.24, decay = 4.2),
                synthWave(987.77, 1046.5, 140, Wave.SINE, 0.22, decay = 3.8)
            )
            AudioStingKind.RIMSHOT -> concat(
                mix(synthWave(220.0, 140.0, 65, Wave.TRIANGLE, 0.30, decay = 8.0), synthNoise(50, 0.20, decay = 14.0)),
                synthWave(0.0, 0.0, 55, Wave.SINE, 0.0, decay = 1.0),
                mix(synthWave(195.0, 110.0, 65, Wave.TRIANGLE, 0.28, decay = 8.0), synthNoise(50, 0.18, decay = 14.0)),
                synthNoise(210, 0.26, decay = 5.5)
            )
            AudioStingKind.AIRHORN -> {
                val horn1 = synthWave(466.16, 468.0, 95, Wave.SAWTOOTH, 0.24, decay = 1.8)
                val horn2 = synthWave(466.16, 468.0, 95, Wave.SAWTOOTH, 0.24, decay = 1.8)
                val hornLong = mix(
                    synthWave(466.16, 464.0, 290, Wave.SAWTOOTH, 0.28, decay = 1.4),
                    synthWave(698.46, 696.0, 290, Wave.SQUARE, 0.10, decay = 1.8)
                )
                concat(horn1, synthWave(0.0, 0.0, 35, Wave.SINE, 0.0, 1.0), horn2, synthWave(0.0, 0.0, 35, Wave.SINE, 0.0, 1.0), hornLong)
            }
            AudioStingKind.WHOOSH_LAUGH -> concat(
                synthWave(520.0, 740.0, 65, Wave.TRIANGLE, 0.24, decay = 6.0),
                synthWave(480.0, 700.0, 65, Wave.TRIANGLE, 0.24, decay = 6.0),
                synthWave(440.0, 680.0, 70, Wave.TRIANGLE, 0.24, decay = 6.0),
                synthWave(600.0, 300.0, 120, Wave.SAWTOOTH, 0.20, decay = 4.0)
            )
            AudioStingKind.BOING_FAIL -> concat(
                synthWave(260.0, 540.0, 110, Wave.SINE, 0.30, decay = 3.2),
                synthWave(540.0, 190.0, 130, Wave.SINE, 0.28, decay = 3.4),
                synthWave(190.0, 360.0, 120, Wave.SINE, 0.24, decay = 4.2)
            )
            AudioStingKind.GONG_FLEX -> mix(
                synthWave(130.81, 128.0, 480, Wave.TRIANGLE, 0.34, decay = 2.1),
                mix(
                    synthWave(196.0, 194.0, 440, Wave.SINE, 0.22, decay = 2.4),
                    synthNoise(120, 0.22, decay = 11.0)
                )
            )
        }
    }

    fun startBattleMusic() {
        synchronized(musicLock) {
            pausedByLifecycle = false
            if (!musicEnabled || musicJob?.isActive == true) return
            val job = scope.launch {
                var track: AudioTrack? = null
                try {
                    val pcm = buildBattleLoopPcm()
                    val byteSize = (pcm.size * 2).coerceAtLeast(4096)
                    track = AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setBufferSizeInBytes(byteSize)
                        .setTransferMode(AudioTrack.MODE_STREAM)
                        .build()

                    synchronized(musicLock) {
                        if (!isActive || !musicEnabled || pausedByLifecycle) {
                            runCatching { track.release() }
                            return@launch
                        }
                        activeMusicTrack = track
                    }
                    track.play()

                    while (isActive && musicEnabled && !pausedByLifecycle) {
                        val written = track.write(pcm, 0, pcm.size)
                        if (written < 0) break
                    }
                } catch (_: Throwable) {
                    // Gracefully skip audio on headless/test devices
                } finally {
                    synchronized(musicLock) {
                        if (activeMusicTrack === track) {
                            activeMusicTrack = null
                        }
                    }
                    runCatching {
                        track?.pause()
                        track?.flush()
                        track?.stop()
                    }
                    runCatching { track?.release() }
                }
            }
            musicJob = job
        }
    }

    fun onAppPaused() {
        val shouldStop = synchronized(musicLock) {
            val wasRunning = musicJob?.isActive == true
            if (wasRunning) pausedByLifecycle = true
            wasRunning
        }
        if (shouldStop) stopMusicInternal(keepPausedFlag = true)
    }

    fun onAppResumed(inBattle: Boolean) {
        val shouldResume = synchronized(musicLock) {
            val resume = pausedByLifecycle && inBattle && musicEnabled
            pausedByLifecycle = false
            resume
        }
        if (shouldResume) startBattleMusic()
    }

    fun stopMusic() {
        stopMusicInternal(keepPausedFlag = false)
    }

    private fun stopMusicInternal(keepPausedFlag: Boolean) {
        val jobToCancel: Job?
        val trackToStop: AudioTrack?
        synchronized(musicLock) {
            if (!keepPausedFlag) pausedByLifecycle = false
            jobToCancel = musicJob
            musicJob = null
            trackToStop = activeMusicTrack
            activeMusicTrack = null
        }
        jobToCancel?.cancel()
        if (trackToStop != null) {
            scope.launch {
                runCatching {
                    trackToStop.pause()
                    trackToStop.flush()
                    trackToStop.stop()
                }
                runCatching { trackToStop.release() }
            }
        }
    }

    fun release() {
        stopMusic()
        scope.cancel()
    }

    private fun buildBattleLoopPcm(): ShortArray {
        val bassNotes = doubleArrayOf(
            82.41, 82.41, 98.00, 82.41,
            110.00, 98.00, 82.41, 73.42,
            82.41, 82.41, 123.47, 110.00,
            98.00, 87.31, 82.41, 65.41
        )
        val leadNotes = doubleArrayOf(
            329.63, 0.0, 392.00, 0.0,
            440.00, 392.00, 329.63, 0.0,
            329.63, 0.0, 493.88, 0.0,
            440.00, 392.00, 329.63, 293.66
        )
        val stepMs = 240
        val stepSize = (sampleRate * stepMs) / 1000
        val out = ShortArray(bassNotes.size * stepSize)
        var offset = 0
        for (i in bassNotes.indices) {
            val bass = synthWave(bassNotes[i], bassNotes[i], stepMs, Wave.TRIANGLE, 0.11, decay = 4.2)
            val lead = if (leadNotes[i] > 0.0) {
                synthWave(leadNotes[i], leadNotes[i], stepMs, Wave.SINE, 0.045, decay = 6.0)
            } else {
                null
            }
            for (j in 0 until stepSize) {
                val b = if (j < bass.size) bass[j].toInt() else 0
                val l = if (lead != null && j < lead.size) lead[j].toInt() else 0
                out[offset + j] = (b + l).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            offset += stepSize
        }
        return out
    }

    private fun playIfEnabled(builder: () -> ShortArray) {
        if (!sfxEnabled) return
        if (!sfxLimiter.tryAcquire()) return
        scope.launch {
            var track: AudioTrack? = null
            try {
                val pcm = builder()
                if (pcm.isEmpty()) return@launch
                track = AudioTrack.Builder()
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
                    .setBufferSizeInBytes((pcm.size * 2).coerceAtLeast(2048))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val waitMs = ((pcm.size.toDouble() / sampleRate) * 1000.0).toLong() + 45L
                delay(waitMs)
            } catch (_: Throwable) {
                // Safely ignore on devices without audio output
            } finally {
                runCatching {
                    track?.stop()
                    track?.release()
                }
                sfxLimiter.release()
            }
        }
    }

    private enum class Wave { SINE, SQUARE, TRIANGLE, SAWTOOTH }

    private fun synthWave(
        freqStart: Double,
        freqEnd: Double,
        durationMs: Int,
        wave: Wave,
        volume: Double = 0.25,
        decay: Double = 4.0
    ): ShortArray {
        val count = ((sampleRate * durationMs) / 1000).coerceAtLeast(1)
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = freqStart + (freqEnd - freqStart) * t
            phase += freq / sampleRate
            val frac = phase - phase.toLong()
            val sample = when (wave) {
                Wave.SINE -> sin(2.0 * PI * phase)
                Wave.SQUARE -> if (frac < 0.5) 1.0 else -1.0
                Wave.TRIANGLE -> 2.0 * abs(2.0 * frac - 1.0) - 1.0
                Wave.SAWTOOTH -> 2.0 * frac - 1.0
            }
            val attack = (i.toDouble() / (sampleRate * 0.004)).coerceIn(0.0, 1.0)
            val env = attack * exp(-decay * t)
            out[i] = (sample * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthNoise(
        durationMs: Int,
        volume: Double = 0.25,
        decay: Double = 10.0
    ): ShortArray {
        val count = ((sampleRate * durationMs) / 1000).coerceAtLeast(1)
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val raw = Random.nextDouble() * 2.0 - 1.0
            val env = (1.0 - t).pow(1.2) * exp(-decay * t * 0.5)
            out[i] = (raw * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun mix(a: ShortArray, b: ShortArray): ShortArray {
        val len = maxOf(a.size, b.size)
        val out = ShortArray(len)
        for (i in 0 until len) {
            val va = if (i < a.size) a[i].toInt() else 0
            val vb = if (i < b.size) b[i].toInt() else 0
            out[i] = (va + vb).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun concat(vararg chunks: ShortArray): ShortArray {
        val total = chunks.sumOf { it.size }
        val out = ShortArray(total)
        var pos = 0
        for (chunk in chunks) {
            chunk.copyInto(out, pos)
            pos += chunk.size
        }
        return out
    }
}
