package com.example.sightline.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import com.example.sightline.game.Cue

private const val TAG = "SightlineAudio"
private const val TICK_HZ = 1760f
private const val TICK_SECONDS = 0.06f
private const val CHIME_HZ = 880f
private const val CHIME_SECONDS = 0.9f

/** Plays generated cues. Each cue gets its own static track; all are released on [release]. */
class CuePlayer {
    private val tracks = mutableListOf<AudioTrack>()

    fun play(cues: List<Cue>) {
        cues.forEach { cue -> playOne(cue) }
    }

    private fun playOne(cue: Cue) {
        val samples = when (cue) {
            Cue.TICK -> sineTone(TICK_HZ, TICK_SECONDS)
            Cue.CHIME -> sineTone(CHIME_HZ, CHIME_SECONDS)
        }
        val track = buildTrack(samples.size)
        val written = track.write(samples, 0, samples.size)
        if (written <= 0) {
            Log.e(TAG, "AudioTrack rejected $cue: wrote $written samples")
            track.release()
            return
        }
        track.play()
        tracks.add(track)
    }

    fun release() {
        tracks.forEach { it.release() }
        tracks.clear()
    }

    private fun buildTrack(sampleCount: Int): AudioTrack =
        AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(DEFAULT_SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(sampleCount * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
}
