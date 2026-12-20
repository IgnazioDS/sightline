package com.example.sightline.game

import com.example.sightline.domain.HeadPose

sealed interface GameEvent {
    /** New head pose, in the scene frame the pictures are drawn in. */
    data class HeadMoved(val pose: HeadPose) : GameEvent

    /** Time passed, in seconds. Drives the intro timer and the shard drift. */
    data class Tick(val deltaSeconds: Float) : GameEvent

    /** Pinch or gaze-pinch on the picture. */
    data object Select : GameEvent

    /** Start the current level again, measuring the player's eye height again. */
    data object Restart : GameEvent

    /** Move from a solved level to the next one; after the last level, back to the first. */
    data object Continue : GameEvent
}
