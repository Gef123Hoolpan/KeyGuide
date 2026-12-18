package com.keyguide.app.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import android.os.Build
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import android.media.AudioManager
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Sound manager for mechanical keyboard clicks.
 * Generates realistic click sounds programmatically - no asset files needed.
 * Uses SoundPool for low-latency playback with multiple simultaneous sounds.
 */
class SoundManager(private val context: Context) {

    private var soundPool: SoundPool? = null
    private val soundIds = mutableMapOf<SoundProfile, Int>()
    private var isInitialized = false
    private var currentProfile: SoundProfile = SoundProfile.MECHANICAL_BLUE
    private var masterVolume: Float = 1.0f
    private var enabled: Boolean = true

    // Sound profiles mimicking different mechanical switch types
    enum class SoundProfile(
        val name: String,
        val description: String,
        val baseFrequency: Double,
        val harmonics: DoubleArray,
        val decayMs: Int,
        val clickIntensity: Float
    ) {
        MECHANICAL_BLUE(
            "Синие (Clicky)",
            "Чёткий клик с тактильным щёлчком",
            2200.0, doubleArrayOf(1.0, 0.5, 0.25, 0.12), 80, 1.0f
        ),
        MECHANICAL_BROWN(
            "Коричневые (Tactile)",
            "Мягкий тактильный шум без громкого клика",
            1800.0, doubleArrayOf(1.0, 0.4, 0.2, 0.1), 60, 0.7f
        ),
        MECHANICAL_RED(
            "Красные (Linear)",
            "Тихий линейный звук нажатия",
            1500.0, doubleArrayOf(1.0, 0.3, 0.15), 50, 0.5f
        ),
        MECHANICAL_BLACK(
            "Чёрные (Heavy Linear)",
            "Глухой тяжёлый звук",
            1200.0, doubleArrayOf(1.0, 0.25, 0.1), 40, 0.4f
        ),
        LOW_PROFILE(
            "Низкий профиль",
            "Для ноутбуков и мембранных клавиатур",
            2500.0, doubleArrayOf(1.0, 0.6, 0.3), 30, 0.3f
        )
    }

    companion object {
        private const val SAMPLE_RATE = 48000
        private const val MAX_POLYPHONY = 8
        private const val TAG = "SoundManager"
    }

    init {
        initialize()
    }

    private fun initialize() {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .setFlags(AudioAttributes.FLAG_LOW_LATENCY)
            .build()

        val builder = SoundPool.Builder()
            .setMaxStreams(MAX_POLYPHONY)
            .setAudioAttributes(attrs)

        soundPool = builder.build()

        soundPool?.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                Log.d(TAG, "Sound $sampleId loaded successfully")
            } else {
                Log.w(TAG, "Sound $sampleId failed to load: $status")
            }
        }

        // Pre-generate all sound profiles
        SoundProfile.values().forEach { profile ->
            generateAndLoadSound(profile)
        }

        isInitialized = true
    }

    /**
     * Generates a mechanical key click waveform programmatically.
     * Creates a realistic click with harmonics and exponential decay.
     */
    private fun generateClickWaveform(profile: SoundProfile): ByteArray {
        val sampleRate = SAMPLE_RATE.toDouble()
        val durationSec = profile.decayMs / 1000.0
        val numSamples = (sampleRate * durationSec).toInt()
        val buffer = ByteBuffer.allocate(numSamples * 2).order(ByteOrder.nativeOrder())

        for (i in 0 until numSamples) {
            val t = i / sampleRate
            var sample = 0.0

            // Base click transient (first few ms) - sharp attack
            val clickDuration = 0.003 // 3ms click transient
            if (t < clickDuration) {
                val clickEnvelope = 1.0 - (t / clickDuration)
                val clickFreq = profile.baseFrequency * 1.5
                sample += Math.sin(2 * Math.PI * clickFreq * t) * clickEnvelope * profile.clickIntensity * 0.5
            }

            // Main tone with harmonics
            val envelope = Math.exp(-t * (1000.0 / profile.decayMs)) // Exponential decay
            profile.harmonics.forEachIndexed { idx, amplitude ->
                val harmonicFreq = profile.baseFrequency * (idx + 1)
                sample += Math.sin(2 * Math.PI * harmonicFreq * t) * amplitude * envelope
            }

            // Add slight noise for realism (air movement)
            val noise = (Math.random() - 0.5) * 0.05 * envelope
            sample += noise

            // Clamp and convert to 16-bit PCM
            val clamped = (sample * 32767.0).coerceIn(-32768.0, 32767.0).toShort()
            buffer.putShort(clamped)
        }

        return buffer.array()
    }

    private fun generateAndLoadSound(profile: SoundProfile) {
        val waveform = generateClickWaveform(profile)
        
        // Save to temporary file for SoundPool.load()
        val file = context.cacheDir.resolve("keyclick_${profile.name}.wav").toFile()
        writeWavFile(file, waveform)
        
        val soundId = soundPool?.load(file.absolutePath, 1) ?: -1
        if (soundId > 0) {
            soundIds[profile] = soundId
        }
        // Clean up temp file after loading (SoundPool reads it immediately)
        file.deleteOnExit()
    }

    private fun writeWavFile(file: java.io.File, pcmData: ByteArray) {
        val sampleRate = SAMPLE_RATE
        val channels = 1
        val bitsPerSample = 16
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8
        val dataSize = pcmData.size
        val fileSize = 36 + dataSize

        val buffer = ByteBuffer.allocate(44 + dataSize).order(ByteOrder.LITTLE_ENDIAN)
        buffer.put("RIFF".toByteArray())
        buffer.putInt(fileSize)
        buffer.put("WAVE".toByteArray())
        buffer.put("fmt ".toByteArray())
        buffer.putInt(16) // PCM format chunk size
        buffer.putShort(1) // Audio format (PCM)
        buffer.putShort(channels.toShort())
        buffer.putInt(sampleRate)
        buffer.putInt(byteRate)
        buffer.putShort(blockAlign.toShort())
        buffer.putShort(bitsPerSample.toShort())
        buffer.put("data".toByteArray())
        buffer.putInt(dataSize)
        buffer.put(pcmData)

        file.writeBytes(buffer.array())
    }

    /** Play a key click sound */
    fun playKeyClick() {
        if (!enabled || !isInitialized) return
        
        val soundId = soundIds[currentProfile] ?: return
        // Play with master volume, slight pitch variation for realism
        val pitch = 0.95f + (Math.random() * 0.1f).toFloat() // 0.95-1.05
        soundPool?.play(soundId, masterVolume, masterVolume, 1, 0, pitch)
    }

    /** Play modifier key sound (slightly different) */
    fun playModifierClick() {
        if (!enabled || !isInitialized) return
        
        val soundId = soundIds[currentProfile] ?: return
        // Lower pitch, softer for modifiers
        soundPool?.play(soundId, masterVolume * 0.7f, masterVolume * 0.7f, 1, 0, 0.85f)
    }

    /** Play error/buzz sound */
    fun playErrorSound() {
        if (!enabled || !isInitialized) return
        
        // Generate a brief error buzz
        CoroutineScope(Dispatchers.IO).launch {
            generateErrorTone()
        }
    }

    private fun generateErrorTone() {
        val sampleRate = SAMPLE_RATE
        val durationMs = 150
        val numSamples = (sampleRate * durationMs / 1000).toInt()
        val buffer = ByteBuffer.allocate(numSamples * 2).order(ByteOrder.nativeOrder())

        for (i in 0 until numSamples) {
            val t = i / sampleRate.toDouble()
            val envelope = Math.exp(-t * 20.0)
            // Dissonant interval (tritone)
            val sample = (Math.sin(2 * Math.PI * 440.0 * t) + Math.sin(2 * Math.PI * 622.0 * t)) * 0.3 * envelope
            val clamped = (sample * 32767.0).coerceIn(-32768.0, 32767.0).toShort()
            buffer.putShort(clamped)
        }

        val file = context.cacheDir.resolve("error_tone.wav").toFile()
        writeWavFile(file, buffer.array())
        val soundId = soundPool?.load(file.absolutePath, 1) ?: -1
        if (soundId > 0) {
            soundPool?.play(soundId, masterVolume * 0.5f, masterVolume * 0.5f, 1, 0, 1f)
        }
        file.deleteOnExit()
    }

    /** Play success chime */
    fun playSuccessSound() {
        if (!enabled || !isInitialized) return
        
        CoroutineScope(Dispatchers.IO).launch {
            val sampleRate = SAMPLE_RATE
            val durationMs = 300
            val numSamples = (sampleRate * durationMs / 1000).toInt()
            val buffer = ByteBuffer.allocate(numSamples * 2).order(ByteOrder.nativeOrder())

            for (i in 0 until numSamples) {
                val t = i / sampleRate.toDouble()
                val envelope = Math.exp(-t * 5.0)
                // Major chord: C5-E5-G5
                val sample = (Math.sin(2 * Math.PI * 523.25 * t) * 0.4 +
                             Math.sin(2 * Math.PI * 659.25 * t) * 0.3 +
                             Math.sin(2 * Math.PI * 783.99 * t) * 0.3) * envelope
                val clamped = (sample * 32767.0).coerceIn(-32768.0, 32767.0).toShort()
                buffer.putShort(clamped)
            }

            val file = context.cacheDir.resolve("success_tone.wav").toFile()
            writeWavFile(file, buffer.array())
            val soundId = soundPool?.load(file.absolutePath, 1) ?: -1
            if (soundId > 0) {
                soundPool?.play(soundId, masterVolume * 0.6f, masterVolume * 0.6f, 1, 0, 1f)
            }
            file.deleteOnExit()
        }
    }

    // Settings
    fun setEnabled(enabled: Boolean) {
        this.enabled = enabled
    }

    fun isEnabled(): Boolean = enabled

    fun setMasterVolume(volume: Float) {
        masterVolume = volume.coerceIn(0f, 1f)
    }

    fun getMasterVolume(): Float = masterVolume

    fun setProfile(profile: SoundProfile) {
        currentProfile = profile
    }

    fun getProfile(): SoundProfile = currentProfile

    fun getAvailableProfiles(): List<SoundProfile> = SoundProfile.values().toList()

    fun release() {
        soundPool?.release()
        soundPool = null
        soundIds.clear()
        isInitialized = false
    }
}

/**
 * Simple AudioTrack-based player for continuous sounds or when SoundPool fails.
 */
class AudioTrackPlayer(private val context: Context) {
    private var audioTrack: AudioTrack? = null
    private val sampleRate = 48000

    fun playTone(frequency: Double, durationMs: Int, volume: Float = 0.5f) {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .setFlags(AudioAttributes.FLAG_LOW_LATENCY)
            .build()

        val format = AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(sampleRate)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()

        val bufferSize = AudioTrack.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val numSamples = (sampleRate * durationMs / 1000).toInt()
        val buffer = ByteBuffer.allocate(numSamples * 2).order(ByteOrder.nativeOrder())

        for (i in 0 until numSamples) {
            val t = i / sampleRate.toDouble()
            val envelope = Math.exp(-t * 10.0)
            val sample = Math.sin(2 * Math.PI * frequency * t) * envelope * volume
            val clamped = (sample * 32767.0).coerceIn(-32768.0, 32767.0).toShort()
            buffer.putShort(clamped)
        }

        audioTrack = AudioTrack(attrs, format, bufferSize, AudioTrack.MODE_STATIC, AudioManager.AUDIO_SESSION_ID_GENERATE)
        audioTrack?.write(buffer.array(), 0, buffer.capacity())
        audioTrack?.play()
    }

    fun release() {
        audioTrack?.release()
        audioTrack = null
    }
}