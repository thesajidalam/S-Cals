package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.sin

object SoundSynthesizer {
    private const val SAMPLE_RATE = 22050
    private val scope = CoroutineScope(Dispatchers.Default)

    // Pre-generated sound byte buffers for Zero-Latency playback
    private var cyberClickBytes: ShortArray? = null
    private var mechanicTapBytes: ShortArray? = null
    private var fluidPopBytes: ShortArray? = null

    init {
        scope.launch {
            pregenerateSounds()
        }
    }

    private fun pregenerateSounds() {
        // 1. Cyber Click: High pitch sweep (sine 3000 Hz -> 500 Hz inside 25ms)
        val clickLength = (SAMPLE_RATE * 0.025).toInt()
        cyberClickBytes = ShortArray(clickLength) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            // Frequency sweep from 2500Hz to 600Hz
            val freq = 2500.0 - (1900.0 * (i.toDouble() / clickLength))
            val phase = 2.0 * Math.PI * freq * t
            val amplitudeEnvelope = 1.0 - (i.toDouble() / clickLength) // linear falloff
            (sin(phase) * 32767.0 * amplitudeEnvelope * 0.4).toInt().toShort()
        }

        // 2. Mechanic Tap: Dense noisy transient (13ms simulation)
        val tapLength = (SAMPLE_RATE * 0.013).toInt()
        mechanicTapBytes = ShortArray(tapLength) { i ->
            val randomNoise = (Math.random() * 2.0 - 1.0)
            val envelope = Math.exp(-6.0 * i.toDouble() / tapLength) // exponential decay
            // High frequency rumble for plastic contact
            val highPassFreq = sin(i.toDouble() * 2.5) * 0.4
            ((randomNoise + highPassFreq) * 32767.0 * envelope * 0.25).toInt().toShort()
        }

        // 3. Fluid Pop: Sinusoidal resonant drop (800Hz damped inside 40ms)
        val popLength = (SAMPLE_RATE * 0.04).toInt()
        fluidPopBytes = ShortArray(popLength) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val freq = 800.0 - (400.0 * (i.toDouble() / popLength))
            val phase = 2.0 * Math.PI * freq * t
            val envelope = sin(Math.PI * (i.toDouble() / popLength)) * Math.exp(-5.0 * i.toDouble() / popLength)
            (sin(phase) * 32767.0 * envelope * 0.7).toInt().toShort()
        }
    }

    fun playSound(profile: String) {
        val soundData = when (profile) {
            "Cyber Click" -> cyberClickBytes
            "Mechanic Tap" -> mechanicTapBytes
            "Fluid Synth Pop" -> fluidPopBytes
            else -> null
        } ?: return

        scope.launch {
            try {
                val audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(soundData.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                audioTrack.write(soundData, 0, soundData.size)
                audioTrack.play()
                // Release native audio block after playback finishes
                scope.launch {
                    kotlinx.coroutines.delay((soundData.size.toDouble() / SAMPLE_RATE * 1000 + 100).toLong())
                    try {
                        audioTrack.stop()
                        audioTrack.release()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
