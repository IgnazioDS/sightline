package com.example.sightline.game

import com.example.sightline.domain.Vec3
import com.example.sightline.domain.signedTurnDegrees
import java.util.Locale
import kotlin.math.sqrt

/** Within this distance of the marker, the player counts as standing on it, in metres. */
const val ON_MARKER_METRES = 0.3f

/** What the card should tell the player to do next, from where the head is now. */
fun guidanceFor(state: GameState): String {
    val level = state.level
    val distance = horizontalDistance(state, level.spot)
    return when {
        distance > ON_MARKER_METRES -> "Walk to the marker, ${metres(distance)} m away."
        !state.facing && turnOf(state) < 0f -> "Turn left to face the picture."
        !state.facing -> "Turn right to face the picture."
        else -> "${state.alignedCount} of ${level.slots.size} shards lined up. Move slightly."
    }
}

private fun horizontalDistance(state: GameState, target: Vec3): Float {
    val dx = target.x - state.eye.x
    val dz = target.z - state.eye.z
    return sqrt(dx * dx + dz * dz)
}

private fun turnOf(state: GameState): Float =
    signedTurnDegrees(state.forward, state.eye, state.level.wallCentre)

/** Metres to one decimal place, always with a dot, whatever the device locale. */
private fun metres(value: Float): String = String.format(Locale.US, "%.1f", value)
