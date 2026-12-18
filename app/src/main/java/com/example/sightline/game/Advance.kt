package com.example.sightline.game

import com.example.sightline.domain.HeadPose

/** One frame: time passes, then the head pose is applied. [pose] is null when tracking has no sample yet. */
fun advance(state: GameState, deltaSeconds: Float, pose: HeadPose?): GameState {
    val timed = reduce(state, GameEvent.Tick(deltaSeconds))
    return if (pose == null) timed else reduce(timed, GameEvent.HeadMoved(pose))
}
