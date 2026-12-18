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

private const val MAX_LIVE_TRACKS = 8

/**
 * Plays generated cues. Each cue gets its own static track. At most [MAX_LIVE_TRACKS] are kept:
 * the oldest is released when a new one arrives, so a long session does not accumulate native audio objects.
 */
class CuePlayer {
    private val tracks = BoundedRing<AudioTrack>(MAX_LIVE_TRACKS)

    fun play(cues: List<Cue>) {
        cues.forEach { cue -> playOne(cue) }
    }

    private fun playOne(cue: Cue) {
        val samples = when (cue) {
            Cue.TICK -> sineTone(TICK_HZ, TICK_SECONDS)
            Cue.CHIME -> sineTone(CHIME_HZ, CHIME_SECONDS)
        }
        val track = try {
            buildTrack(samples.size)
        } catch (error: IllegalStateException) {
            Log.e(TAG, "AudioTrack could not be built for $cue", error)
            return
        } catch (error: UnsupportedOperationException) {
            Log.e(TAG, "AudioTrack format unsupported for $cue", error)
            return
        }
        val written = track.write(samples, 0, samples.size)
        if (written <= 0) {
            Log.e(TAG, "AudioTrack rejected $cue: wrote $written samples")
            track.release()
            return
        }
        track.play()
        tracks.add(track).forEach { it.release() }
    }

    fun release() {
        tracks.clear().forEach { it.release() }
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
