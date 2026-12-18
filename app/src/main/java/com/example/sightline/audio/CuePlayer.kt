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
private const val MISS_HZ = 220f
private const val MISS_SECONDS = 0.15f

private const val MAX_LIVE_TRACKS = 8

/**
 * Plays generated cues. Each cue gets its own static track. At most [MAX_LIVE_TRACKS] are kept:
 * the oldest is retired when a new one arrives, so a long session does not accumulate native audio objects.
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
            Cue.MISS -> sineTone(MISS_HZ, MISS_SECONDS)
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
        tracks.add(track).forEach { retire(it) }
    }

    fun release() {
        tracks.clear().forEach { retire(it) }
    }

    /** Stops a track before releasing it, so a cue still sounding is cut off rather than left playing. */
    private fun retire(track: AudioTrack) {
        try {
            track.stop()
        } catch (error: IllegalStateException) {
            Log.w(TAG, "AudioTrack was not playing when retired", error)
        }
        track.release()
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
