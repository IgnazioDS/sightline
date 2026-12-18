package com.example.sightline.ui

import android.util.Log
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.sightline.audio.CuePlayer
import com.example.sightline.game.GameEvent
import com.example.sightline.game.GameState
import com.example.sightline.game.advance
import com.example.sightline.game.cardFor
import com.example.sightline.game.cuesFor
import com.example.sightline.game.reduce
import com.example.sightline.platform.HeadPoseSource
import com.example.sightline.platform.LevelScene
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.gesture.detectSpatialTapGesture
import kotlinx.coroutines.isActive
import kotlin.math.min

private const val MAX_FRAME_SECONDS = 0.1f
private const val NANOS_PER_SECOND = 1e9f
private const val LOG_INTERVAL_NANOS = 1_000_000_000L
private const val TAG = "SightlineScreen"
private const val CARD_ID = "card"
private val CARD_POSITION = Vector3(0f, 0.85f, -2.15f)

/** Level 1 screen: runs the frame loop, draws the picture and card in 3D, and handles pinch. */
@Composable
fun SightlineScreen() {
    val context = LocalContext.current
    val head = remember { HeadPoseSource() }
    val scene = remember { LevelScene() }
    val cues = remember { CuePlayer() }
    var state by remember { mutableStateOf(GameState()) }
    val onSelect by rememberUpdatedState { state = reduce(state, GameEvent.Select) }

    DisposableEffect(Unit) {
        head.start()
        onDispose {
            head.stop()
            scene.release()
            cues.release()
        }
    }

    LaunchedEffect(Unit) {
        var lastFrame = -1L
        var lastLog = 0L
        while (isActive) {
            val now = withFrameNanos { it }
            val delta = if (lastFrame < 0L) 0f else min(MAX_FRAME_SECONDS, (now - lastFrame) / NANOS_PER_SECOND)
            lastFrame = now
            val next = advance(state, delta, head.latestEye())
            cues.play(cuesFor(state, next))
            state = next
            scene.render(next)
            if (now - lastLog >= LOG_INTERVAL_NANOS) {
                lastLog = now
                Log.i(TAG, "phase=${next.phase} aligned=${next.alignedCount} eye=${next.eye} t=${next.seconds}")
            }
        }
    }

    SpatialView(
        modifier = Modifier.size(2000.dp, 1440.dp).pointerInput(Unit) {
            detectSpatialTapGesture(context, null) { onSelect() }
        },
        initial = { content, attachments ->
            scene.attach(content)
            attachments.entity(CARD_ID)?.let { card ->
                card.components.get<TransformComponent>()?.setPosition(CARD_POSITION)
                content.addEntity(card)
            }
        },
        attachments = {
            AttachmentPanel(id = CARD_ID) {
                CardPanel(
                    card = cardFor(state),
                    onRestart = { state = reduce(state, GameEvent.Restart) },
                )
            }
        },
    )
}
