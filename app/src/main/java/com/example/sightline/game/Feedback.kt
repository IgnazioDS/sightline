package com.example.sightline.game

/** Short sound cues for a state change. The player hears them; the reducer does not. */
enum class Cue { TICK, CHIME }

/** Cues implied by moving from [previous] to [next]. Pure, so it is unit-tested. */
fun cuesFor(previous: GameState, next: GameState): List<Cue> = buildList {
    if (next.alignedCount > previous.alignedCount) add(Cue.TICK)
    if (previous.phase != Phase.SOLVED && next.phase == Phase.SOLVED) add(Cue.CHIME)
}
