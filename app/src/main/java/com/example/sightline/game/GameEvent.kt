package com.example.sightline.game

import com.example.sightline.domain.Vec3

sealed interface GameEvent {
    /** New head position, metres, room frame. */
    data class HeadMoved(val eye: Vec3) : GameEvent

    /** Time passed, in seconds. Drives the intro timer and the shard drift. */
    data class Tick(val deltaSeconds: Float) : GameEvent

    /** Pinch or gaze-pinch on the lock glyph. */
    data object Select : GameEvent

    data object Restart : GameEvent
}
