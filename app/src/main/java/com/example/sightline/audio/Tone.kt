package com.example.sightline.audio

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

const val DEFAULT_SAMPLE_RATE = 44_100
private const val PEAK_AMPLITUDE = 0.5
private const val ATTACK_SECONDS = 0.005f
private const val DECAY_TAIL = 6f

/**
 * Generates a mono 16-bit sine tone with a short linear attack and an exponential decay.
 * The envelope ends at exp(-6), so the last sample is close to silence.
 */
fun sineTone(
    frequency: Float,
    seconds: Float,
    sampleRate: Int = DEFAULT_SAMPLE_RATE,
): ShortArray {
    val count = (seconds * sampleRate).toInt()
    return ShortArray(count) { index ->
        val t = index.toFloat() / sampleRate
        val attack = min(1f, t / ATTACK_SECONDS)
        val decay = exp(-DECAY_TAIL * t / seconds).toDouble()
        val value = sin(2.0 * PI * frequency * t) * PEAK_AMPLITUDE * attack * decay
        (value * Short.MAX_VALUE).toInt().toShort()
    }
}
