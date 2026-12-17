package com.example.sightline.game

import com.example.sightline.domain.Vec3

/** One frame: time passes, then the head position is applied. [eye] is null when tracking has no pose yet. */
fun advance(state: GameState, deltaSeconds: Float, eye: Vec3?): GameState {
    val timed = reduce(state, GameEvent.Tick(deltaSeconds))
    return if (eye == null) timed else reduce(timed, GameEvent.HeadMoved(eye))
}
