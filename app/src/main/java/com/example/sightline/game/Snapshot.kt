package com.example.sightline.game

import com.example.sightline.domain.Levels

/**
 * What the screen shows. Compared by value: the UI redraws only when this changes, not on every frame.
 */
data class ScreenSnapshot(
    val card: CardCopy,
    val aligned: List<Boolean>,
    val facing: Boolean,
    val levelNumber: Int,
    val levelCount: Int,
)

fun snapshotOf(state: GameState): ScreenSnapshot = ScreenSnapshot(
    card = cardFor(state),
    aligned = state.aligned,
    facing = state.facing,
    levelNumber = state.levelIndex + 1,
    levelCount = Levels.all.size,
)
