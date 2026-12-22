package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.game.RadioStation
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Ultra-lightweight 100% offline procedural 1980s synthwave radio & throttled SFX engine.
 * Designed for low-RAM (1GB) Android devices: single reused AudioTrack slot for SFX,
 * cached 16kHz PCM waveforms, strict per-sound cooldowns, and non-blocking coroutine delays.
 */
class RetroAudioEngine {
    private val sampleRate = 16000
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null
    private val sfxPlaying = AtomicBoolean(false)
    private val pcmCache = ConcurrentHashMap<String, ShortArray>()
    private val lastPlayedMs = ConcurrentHashMap<String, Long>()

    @Volatile private var station: RadioStation = RadioStation.PINK_FM
    @Volatile private var sfxEnabled: Boolean = true
    @Volatile private var paused: Boolean = false
    @Volatile private var lowRamMode: Boolean = false

    fun setLowRamMode(enabled: Boolean) {
        lowRamMode = enabled
    }

    fun setRadioStation(newStation: RadioStation) {
        station = newStation
        restartMusicLoop()
    }

    fun setSfxEnabled(enabled: Boolean) {
        sfxEnabled = enabled
    }

    fun setPaused(isPaused: Boolean) {
        paused = isPaused
        if (isPaused) {
            stopMusic()
        } else {
            restartMusicLoop()
        }
    }

    fun start() {
        if (!paused && station != RadioStation.OFF) {
            restartMusicLoop()
        }
    }

    fun trimMemory() {
        pcmCache.clear()
        lastPlayedMs.clear()
    }

    fun release() {
        stopMusic()
        pcmCache.clear()
        lastPlayedMs.clear()
        scope.cancel()
    }

    private fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    private fun restartMusicLoop() {
        stopMusic()
        val current = station
        if (paused || current == RadioStation.OFF) return

        musicJob = scope.launch {
            var track: AudioTrack? = null
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                ).coerceAtLeast(1024)

                val bufBytes = if (lowRamMode) minBuf else minBuf * 2
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(bufBytes)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                track.play()

                val chordsPink = arrayOf(
                    doubleArrayOf(174.61, 220.00, 261.63, 329.63),
                    doubleArrayOf(196.00, 246.94, 293.66, 329.63),
                    doubleArrayOf(164.81, 196.00, 246.94, 329.63),
                    doubleArrayOf(220.00, 261.63, 329.63, 392.00),
                )
                val bassPink = doubleArrayOf(87.31, 98.00, 82.41, 110.00)
                val arpPink = doubleArrayOf(349.23, 440.00, 523.25, 440.00, 392.00, 493.88, 587.33, 493.88)

                val chordsNight = arrayOf(
                    doubleArrayOf(146.83, 174.61, 220.00, 261.63),
                    doubleArrayOf(116.54, 146.83, 174.61, 220.00),
                    doubleArrayOf(130.81, 164.81, 196.00, 246.94),
                    doubleArrayOf(110.00, 146.83, 164.81, 220.00),
                )
                val bassNight = doubleArrayOf(73.42, 58.27, 65.41, 55.00)
                val arpNight = doubleArrayOf(293.66, 349.23, 440.00, 349.23, 261.63, 329.63, 392.00, 329.63)

                val chords = if (current == RadioStation.PINK_FM) chordsPink else chordsNight
                val bassNotes = if (current == RadioStation.PINK_FM) bassPink else bassNight
                val arpNotes = if (current == RadioStation.PINK_FM) arpPink else arpNight
                val bpm = if (current == RadioStation.PINK_FM) 98.0 else 86.0
                val stepSamples = (sampleRate * (60.0 / bpm) / 2.0).toInt().coerceAtLeast(512)
                val buf = ShortArray(stepSamples)
                var step = 0
                var phasePad = 0.0
                var phaseBass = 0.0

                while (isActive && !paused && station == current) {
                    val chordIdx = (step / 8) % chords.size
                    val chord = chords[chordIdx]
                    val bassFreq = bassNotes[chordIdx]
                    val arpFreq = arpNotes[step % arpNotes.size]
                    val isBassBeat = step % 2 == 0
                    val isSoftHat = step % 2 == 1

                    for (i in 0 until stepSamples) {
                        val tNorm = i.toDouble() / stepSamples
                        val envArp = (1.0 - tNorm).let { it * it }
                        val envBass = if (isBassBeat) (1.0 - tNorm * 0.7) else 0.35

                        var pad = 0.0
                        // On low-RAM devices, synthesize a lighter 2-note pad chord to cut CPU in half
                        val chordLimit = if (lowRamMode) 2 else chord.size
                        for (ci in 0 until chordLimit) {
                            pad += sin(2.0 * PI * chord[ci] * (phasePad / sampleRate))
                        }
                        pad *= if (lowRamMode) 0.04 else 0.025

                        val bAngle = 2.0 * PI * bassFreq * (phaseBass / sampleRate)
                        val bass = (sin(bAngle) * 0.75 + sin(bAngle * 2.0) * 0.25) * 0.065 * envBass
                        val arp = sin(2.0 * PI * arpFreq * (i.toDouble() / sampleRate)) * 0.04 * envArp
                        val tick = if (isSoftHat && i < 180) (sin(i * 1.9) * (1.0 - i / 180.0)) * 0.015 else 0.0

                        val sample = (pad + bass + arp + tick).coerceIn(-0.9, 0.9)
                        buf[i] = (sample * Short.MAX_VALUE).toInt().toShort()
                        phasePad += 1.0
                        phaseBass += 1.0
                    }
                    // Prevent double precision drift on very long sessions
                    if (phasePad > sampleRate * 600.0) phasePad %= sampleRate
                    if (phaseBass > sampleRate * 600.0) phaseBass %= sampleRate

                    track.write(buf, 0, buf.size)
                    step++
                }
            } catch (_: Throwable) {
                // Gracefully ignore audio errors on low-RAM/restricted devices
            } finally {
                try {
                    track?.stop()
                } catch (_: Throwable) {
                }
                try {
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    fun playPickup() = playToneSequence("pickup", doubleArrayOf(587.33, 783.99, 1046.50), 55, 0.14, 120L)
    fun playCarDoor() = playToneSequence("door", doubleArrayOf(180.0, 120.0), 50, 0.15, 220L)
    fun playPulseWave() = playToneSequence("pulse", doubleArrayOf(440.0, 320.0, 220.0, 520.0), 42, 0.13, 280L)
    fun playBump() = playToneSequence("bump", doubleArrayOf(135.0, 90.0), 42, 0.16, 260L)
    fun playTurbo() = playToneSequence("turbo", doubleArrayOf(280.0, 420.0, 560.0), 48, 0.11, 240L)
    fun playMissionSuccess() = playToneSequence("success", doubleArrayOf(523.25, 659.25, 783.99, 1046.50), 100, 0.16, 400L)
    fun playMissionFail() = playToneSequence("fail", doubleArrayOf(311.13, 277.18, 220.00), 120, 0.14, 400L)
    fun playShotPistol() = playToneSequence("pistol", doubleArrayOf(720.0, 420.0), 26, 0.12, 95L)
    fun playShotSmg() = playToneSequence("smg", doubleArrayOf(860.0, 560.0), 20, 0.09, 75L)
    fun playShotShotgun() = playToneSequence("shotgun", doubleArrayOf(240.0, 150.0, 95.0), 34, 0.16, 150L)
    fun playSonicLaunch() = playToneSequence("sonic", doubleArrayOf(360.0, 520.0, 740.0, 460.0), 36, 0.13, 180L)
    fun playHitTarget() = playToneSequence("hit", doubleArrayOf(300.0, 190.0), 24, 0.11, 120L)
    fun playDriftBank() = playToneSequence("drift", doubleArrayOf(659.25, 880.00, 1174.66), 46, 0.12, 260L)
    fun playEjectTumble() = playToneSequence("eject", doubleArrayOf(260.0, 175.0, 120.0), 55, 0.16, 220L)
    fun playRoll() = playToneSequence("roll", doubleArrayOf(380.0, 260.0), 38, 0.11, 200L)
    fun playHorn() = playToneSequence("horn", doubleArrayOf(392.0, 493.88), 90, 0.14, 300L)
    fun playSlash() = playToneSequence("slash", doubleArrayOf(640.0, 320.0, 180.0), 22, 0.13, 140L)
    fun playShotPlasma() = playToneSequence("plasma", doubleArrayOf(980.0, 620.0, 440.0), 22, 0.12, 100L)
    fun playCheat() = playToneSequence("cheat", doubleArrayOf(523.25, 659.25, 783.99, 1046.50, 1318.50), 55, 0.15, 250L)

    private fun playToneSequence(
        key: String,
        freqs: DoubleArray,
        noteMs: Int,
        volume: Double,
        cooldownMs: Long,
    ) {
        if (!sfxEnabled || paused) return
        val nowMs = System.nanoTime() / 1_000_000L
        val prev = lastPlayedMs[key] ?: 0L
        if (nowMs - prev < cooldownMs) return
        // Single active SFX slot guarantees zero native AudioTrack exhaustion on 1GB RAM devices
        if (!sfxPlaying.compareAndSet(false, true)) return
        lastPlayedMs[key] = nowMs

        scope.launch {
            var track: AudioTrack? = null
            try {
                val pcm = pcmCache.getOrPut(key) {
                    val samplesPerNote = ((sampleRate * noteMs) / 1000).coerceAtLeast(32)
                    val totalSamples = samplesPerNote * freqs.size
                    val arr = ShortArray(totalSamples)
                    for (n in freqs.indices) {
                        val f = freqs[n]
                        val start = n * samplesPerNote
                        for (i in 0 until samplesPerNote) {
                            val env = 1.0 - (i.toDouble() / samplesPerNote)
                            val wave = sin(2.0 * PI * f * (i.toDouble() / sampleRate))
                            val s = (wave * env * volume).coerceIn(-0.9, 0.9)
                            arr[start + i] = (s * Short.MAX_VALUE).toInt().toShort()
                        }
                    }
                    arr
                }

                val minStaticBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                ).coerceAtLeast(1024)
                val bufSize = (pcm.size * 2).coerceAtLeast(minStaticBuf)

                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(bufSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                delay((noteMs * freqs.size + 35).toLong())
            } catch (_: Throwable) {
                // Never crash the app from audio hardware or memory pressure
            } finally {
                try {
                    track?.stop()
                } catch (_: Throwable) {
                }
                try {
                    track?.release()
                } catch (_: Throwable) {
                }
                sfxPlaying.set(false)
            }
        }
    }
}
