package com.example.sightline.game

import com.example.sightline.domain.Level1

data class CardCopy(val headline: String, val hint: String)

/** Text shown on the card for each phase. */
fun cardFor(state: GameState): CardCopy = when (state.phase) {
    Phase.INTRO -> CardCopy(
        headline = "Find where it lines up.",
        hint = "Floating shards form a picture from one spot.",
    )
    Phase.SEARCHING -> CardCopy(
        headline = "Only one spot shows the picture.",
        hint = if (state.rejectedSelects > 0) {
            "Keep looking."
        } else {
            "${state.alignedCount} of ${Level1.slots.size} shards lined up. Walk and turn."
        },
    )
    Phase.ARMED -> CardCopy(
        headline = "Pinch to lock.",
        hint = "All ${Level1.slots.size} shards line up.",
    )
    Phase.SOLVED -> CardCopy(
        headline = "Sightline found.",
        hint = "Restart to play again.",
    )
}
