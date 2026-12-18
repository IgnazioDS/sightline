package com.example.sightline.game

/** Short sound cues for a state change. The player hears them; the reducer does not. */
enum class Cue { TICK, CHIME, MISS }

/** Cues implied by moving from [previous] to [next]. Pure, so it is unit-tested. */
fun cuesFor(previous: GameState, next: GameState): List<Cue> = buildList {
    if (next.alignedCount > previous.alignedCount) add(Cue.TICK)
    if (next.rejectedSelects > previous.rejectedSelects) add(Cue.MISS)
    if (previous.phase != Phase.SOLVED && next.phase == Phase.SOLVED) add(Cue.CHIME)
}
