package com.example.sightline.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ToneTest {
    @Test
    fun sample_count_matches_duration_and_rate() {
        val samples = sineTone(frequency = 880f, seconds = 0.5f, sampleRate = 44100)
        assertEquals(22050, samples.size)
    }

    @Test
    fun peak_stays_below_ninety_percent_of_full_scale() {
        val samples = sineTone(frequency = 1760f, seconds = 0.06f, sampleRate = 44100)
        val peak = samples.maxOf { abs(it.toInt()) }
        assertTrue(peak <= (0.9 * Short.MAX_VALUE))
        assertTrue(peak > 0)
    }

    @Test
    fun envelope_starts_and_ends_near_silence() {
        val samples = sineTone(frequency = 1760f, seconds = 0.06f, sampleRate = 44100)
        assertEquals(0, samples.first().toInt())
        assertTrue(abs(samples.last().toInt()) < 0.02 * Short.MAX_VALUE)
    }
}
