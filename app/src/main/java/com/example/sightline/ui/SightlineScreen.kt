package com.example.sightline.ui

import android.util.Log
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.sightline.audio.CuePlayer
import com.example.sightline.game.EventInbox
import com.example.sightline.game.GameEvent
import com.example.sightline.game.GameState
import com.example.sightline.game.advance
import com.example.sightline.game.cuesFor
import com.example.sightline.game.reduce
import com.example.sightline.game.snapshotOf
import com.example.sightline.game.toEvent
import com.example.sightline.platform.HeadPoseSource
import com.example.sightline.platform.LevelScene
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.gesture.detectSpatialTapGesture
import kotlinx.coroutines.isActive
import java.util.Locale
import kotlin.math.min

private const val MAX_FRAME_SECONDS = 0.1f
private const val NANOS_PER_SECOND = 1e9f
private const val LOG_INTERVAL_NANOS = 1_000_000_000L
private const val TAG = "SightlineScreen"
private const val CARD_ID = "card"
private const val PROGRESS_ID = "progress"

/**
 * The picture screen. The frame loop owns the game state: it advances time and the head pose, then applies the
 * events that taps and buttons posted. Compose only redraws when the snapshot it shows changes.
 */
@Composable
fun SightlineScreen() {
    val context = LocalContext.current
    val head = remember { HeadPoseSource() }
    val scene = remember { LevelScene() }
    val cues = remember { CuePlayer() }
    val inbox = remember { EventInbox() }
    var snapshot by remember { mutableStateOf(snapshotOf(GameState())) }

    DisposableEffect(Unit) {
        head.start()
        onDispose {
            head.stop()
            scene.release()
            cues.release()
        }
    }

    LaunchedEffect(Unit) {
        var state = GameState()
        var lastFrame = -1L
        var lastLog = 0L
        while (isActive) {
            val now = withFrameNanos { it }
            val delta = if (lastFrame < 0L) 0f else min(MAX_FRAME_SECONDS, (now - lastFrame) / NANOS_PER_SECOND)
            lastFrame = now
            val before = state
            val next = inbox.drain().fold(advance(before, delta, head.latestPose())) { current, event ->
                reduce(current, event)
            }
            cues.play(cuesFor(before, next))
            state = next
            scene.render(next)
            val shown = snapshotOf(next)
            if (shown != snapshot) snapshot = shown
            if (now - lastLog >= LOG_INTERVAL_NANOS) {
                lastLog = now
                Log.i(TAG, statusLine(next))
            }
        }
    }

    SpatialView(
        modifier = Modifier.size(2000.dp, 1440.dp).pointerInput(Unit) {
            detectSpatialTapGesture(context, null) { inbox.post(GameEvent.Select) }
        },
        initial = { content, attachments ->
            scene.attach(content, attachments.entity(CARD_ID), attachments.entity(PROGRESS_ID))
            head.useScene(content.localSpatialCoordinateSpace.origin)
        },
        attachments = {
            AttachmentPanel(id = CARD_ID) {
                CardPanel(card = snapshot.card, onButton = { button -> inbox.post(button.toEvent()) })
            }
            AttachmentPanel(id = PROGRESS_ID) {
                ProgressPanel(snapshot = snapshot)
            }
        },
    )
}

/** One log line a second: enough to follow a run from `adb logcat -s SightlineScreen`. */
private fun statusLine(state: GameState): String {
    val eye = state.eye
    val place = String.format(Locale.ROOT, "eye=(%.2f, %.2f, %.2f) lift=%.2f", eye.x, eye.y, eye.z, state.pictureLift)
    return "picture=${state.levelIndex + 1} phase=${state.phase} aligned=${state.alignedCount} " +
        "facing=${state.facing} $place"
}
