package com.example.sightline.game

import com.example.sightline.domain.Vec3

/** Pure state transition. Never mutates [state]. */
fun reduce(state: GameState, event: GameEvent): GameState = when (event) {
    is GameEvent.HeadMoved -> withEye(state, event.eye)
    is GameEvent.Tick -> withTime(state, state.seconds + event.deltaSeconds)
    GameEvent.Select -> select(state)
    GameEvent.Restart -> GameState(eye = state.eye)
}

private fun withEye(state: GameState, eye: Vec3): GameState =
    if (state.phase == Phase.SOLVED) state else refresh(state.copy(eye = eye))

private fun withTime(state: GameState, seconds: Float): GameState {
    if (state.phase == Phase.SOLVED) return state.copy(seconds = seconds)
    val phase =
        if (state.phase == Phase.INTRO && seconds >= INTRO_SECONDS) Phase.SEARCHING else state.phase
    return refresh(state.copy(seconds = seconds, phase = phase))
}

private fun select(state: GameState): GameState = when (state.phase) {
    Phase.ARMED -> state.copy(phase = Phase.SOLVED, solvedAtSeconds = state.seconds)
    Phase.INTRO, Phase.SEARCHING -> state.copy(rejectedSelects = state.rejectedSelects + 1)
    Phase.SOLVED -> state
}

/** Recomputes alignment and moves between SEARCHING and ARMED. INTRO and SOLVED keep their phase. */
private fun refresh(state: GameState): GameState {
    val flags = alignedFlags(state.eye, state.seconds)
    val phase = when (state.phase) {
        Phase.SEARCHING, Phase.ARMED -> if (allAligned(flags)) Phase.ARMED else Phase.SEARCHING
        else -> state.phase
    }
    return state.copy(aligned = flags, phase = phase)
}
