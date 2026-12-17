package com.example.sightline.game

import com.example.sightline.domain.Level1
import com.example.sightline.domain.Vec3

enum class Phase { INTRO, SEARCHING, ARMED, SOLVED }

/** Immutable snapshot of one level. Every change returns a new copy. */
data class GameState(
    val phase: Phase = Phase.INTRO,
    val eye: Vec3 = Level1.startEye,
    val seconds: Float = 0f,
    val aligned: List<Boolean> = List(Level1.slots.size) { false },
    val rejectedSelects: Int = 0,
    val solvedAtSeconds: Float? = null,
) {
    val alignedCount: Int get() = aligned.count { it }
}
