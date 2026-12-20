package com.example.sightline.game

import com.example.sightline.domain.Calibration
import com.example.sightline.domain.HeadPose
import com.example.sightline.domain.isFacing
import com.example.sightline.domain.signedTurnDegrees

/** Pure state transition. Never mutates [state]. */
fun reduce(state: GameState, event: GameEvent): GameState = when (event) {
    is GameEvent.HeadMoved -> withPose(state, event.pose)
    is GameEvent.Tick -> withTime(state, state.seconds + event.deltaSeconds)
    GameEvent.Select -> select(state)
    // Restart also measures the eye height again, so a start made sitting down or mid-step can be fixed in place.
    // The old lift stays until the next pose, because events are applied after the frame's pose.
    GameEvent.Restart -> restartLevel(state, state.levelIndex).copy(remeasureHeight = true)
    GameEvent.Continue -> continueFrom(state)
}

private fun continueFrom(state: GameState): GameState {
    if (state.phase != Phase.SOLVED) return state
    val next = if (state.isFinalLevel) 0 else state.levelIndex + 1
    return restartLevel(state, next)
}

/** Starts [index] with the calibration and the current head pose kept, so the card does not flicker. */
private fun restartLevel(state: GameState, index: Int): GameState =
    startLevel(index, state.calibration).copy(eye = state.eye, forward = state.forward)

private fun withPose(state: GameState, pose: HeadPose): GameState {
    if (state.phase == Phase.SOLVED) return state
    val kept = state.calibration?.takeUnless { state.remeasureHeight }
    val calibration = kept ?: Calibration.fromFirstPose(pose.position)
    return refresh(
        state.copy(
            calibration = calibration,
            remeasureHeight = false,
            eye = calibration.toRoom(pose.position),
            forward = pose.forward,
        )
    )
}

private fun withTime(state: GameState, seconds: Float): GameState {
    if (state.phase == Phase.SOLVED) return state.copy(seconds = seconds)
    val phase =
        if (state.phase == Phase.INTRO && seconds >= INTRO_SECONDS) Phase.SEARCHING else state.phase
    return refresh(state.copy(seconds = seconds, phase = phase))
}

private fun select(state: GameState): GameState = when (state.phase) {
    Phase.ARMED -> state.copy(phase = Phase.SOLVED, solvedAtSeconds = state.seconds)
    Phase.INTRO, Phase.SEARCHING -> state.copy(rejectedSelects = state.rejectedSelects + 1)
    Phase.SOLVED -> pinchToContinue(state)
}

/**
 * A pinch on the solved picture moves on, so the picture itself is the next button. The first second after
 * solving is ignored, so the pinch that solved the level cannot also skip past it.
 */
private fun pinchToContinue(state: GameState): GameState {
    val solvedAt = state.solvedAtSeconds ?: return state
    return if (state.seconds - solvedAt >= PINCH_TO_CONTINUE_DELAY_SECONDS) continueFrom(state) else state
}

private const val PINCH_TO_CONTINUE_DELAY_SECONDS = 1f

/**
 * Recomputes alignment and facing, and moves between SEARCHING and ARMED. The level is armed only when every
 * shard lines up from the spot and the head faces the picture. INTRO and SOLVED keep their phase.
 */
private fun refresh(state: GameState): GameState {
    val level = state.level
    val flags = alignedFlags(level, state.eye, state.seconds)
    val facing = isFacing(signedTurnDegrees(state.forward, state.eye, level.wallCentre))
    val phase = when (state.phase) {
        Phase.SEARCHING, Phase.ARMED -> if (allAligned(flags) && facing) Phase.ARMED else Phase.SEARCHING
        else -> state.phase
    }
    return state.copy(aligned = flags, facing = facing, phase = phase)
}
