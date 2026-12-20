package com.example.sightline.game

import com.example.sightline.domain.Calibration
import com.example.sightline.domain.Level
import com.example.sightline.domain.Levels
import com.example.sightline.domain.ROOM_START_EYE
import com.example.sightline.domain.Vec3

enum class Phase { INTRO, SEARCHING, ARMED, SOLVED }

/** Immutable snapshot of play. Every change returns a new copy. */
data class GameState(
    val levelIndex: Int = 0,
    val phase: Phase = Phase.INTRO,
    val calibration: Calibration? = null,
    /** True after Restart: the next head pose measures the eye height again. Until then the picture stays put. */
    val remeasureHeight: Boolean = false,
    val eye: Vec3 = ROOM_START_EYE,
    val forward: Vec3 = Vec3(0f, 0f, -1f),
    val seconds: Float = 0f,
    val aligned: List<Boolean> = List(Levels.all[0].slots.size) { false },
    val facing: Boolean = false,
    val rejectedSelects: Int = 0,
    val solvedAtSeconds: Float? = null,
) {
    val level: Level get() = Levels.all[levelIndex]
    val alignedCount: Int get() = aligned.count { it }
    val isFinalLevel: Boolean get() = levelIndex == Levels.all.lastIndex

    /** How far the picture is raised to meet the player's eye. Zero until the height is measured. */
    val pictureLift: Float get() = calibration?.lift ?: 0f
}

/** A fresh level, keeping the calibration the player has already made. */
fun startLevel(index: Int, calibration: Calibration?): GameState = GameState(
    levelIndex = index,
    calibration = calibration,
    aligned = List(Levels.all[index].slots.size) { false },
)
