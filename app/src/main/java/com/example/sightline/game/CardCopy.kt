package com.example.sightline.game

import com.example.sightline.domain.Levels

/**
 * A button on the card. Restart plays the same picture again and measures your eye height again; the others move
 * on.
 */
enum class CardButton(val label: String) {
    RESTART("Restart"),
    NEXT("Next picture"),
    PLAY_AGAIN("Play again"),
}

/** The game event a card button sends. */
fun CardButton.toEvent(): GameEvent = when (this) {
    CardButton.RESTART -> GameEvent.Restart
    CardButton.NEXT, CardButton.PLAY_AGAIN -> GameEvent.Continue
}

/** Text shown on the card. [button] is null when there is nothing to press yet. */
data class CardCopy(val headline: String, val hint: String, val button: CardButton?)

/** Text shown on the card for each phase. */
fun cardFor(state: GameState): CardCopy = when (state.phase) {
    Phase.INTRO -> introCopy(state.levelIndex)
    Phase.SEARCHING -> CardCopy(
        headline = "Only one spot shows the picture.",
        hint = guidanceFor(state),
        button = CardButton.RESTART,
    )
    Phase.ARMED -> CardCopy(
        headline = "Pinch to lock.",
        hint = "Gaze at the picture and pinch.",
        button = CardButton.RESTART,
    )
    Phase.SOLVED -> solvedCopy(state)
}

private fun introCopy(levelIndex: Int): CardCopy =
    if (levelIndex == 0) {
        CardCopy(
            headline = "Find where it lines up.",
            hint = "Walk to the marker on the floor and face the picture.",
            button = null,
        )
    } else {
        CardCopy(
            headline = "A second picture hangs on your right.",
            hint = "Turn right, then walk to the marker on the floor.",
            button = null,
        )
    }

private fun solvedCopy(state: GameState): CardCopy {
    val total = Levels.all.size
    return if (state.isFinalLevel) {
        CardCopy(
            headline = "Sightline found.",
            hint = "All $total pictures found. Pinch to play again.",
            button = CardButton.PLAY_AGAIN,
        )
    } else {
        CardCopy(
            headline = "Sightline found.",
            hint = "Pinch the picture to continue.",
            button = CardButton.NEXT,
        )
    }
}
