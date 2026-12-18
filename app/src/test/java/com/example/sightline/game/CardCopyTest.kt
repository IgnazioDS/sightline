package com.example.sightline.game

import com.example.sightline.domain.Level1
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CardCopyTest {
    @Test
    fun each_phase_has_a_headline() {
        Phase.entries.forEach { phase ->
            assertTrue(cardFor(GameState(phase = phase)).headline.isNotBlank())
        }
    }

    @Test
    fun rejected_select_asks_the_player_to_keep_looking() {
        val state = GameState(phase = Phase.SEARCHING, rejectedSelects = 1)
        assertEquals("Keep looking.", cardFor(state).hint)
    }

    @Test
    fun searching_shows_progress_out_of_the_piece_count() {
        val state = GameState(phase = Phase.SEARCHING, aligned = List(8) { it < 3 })
        assertTrue(cardFor(state).hint.startsWith("3 of ${Level1.slots.size}"))
    }
}
