package com.example.sightline.game

import com.example.sightline.domain.Levels
import com.example.sightline.domain.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
    fun intro_has_no_button_so_the_player_is_not_offered_restart_before_play() {
        assertNull(cardFor(GameState(phase = Phase.INTRO)).button)
    }

    @Test
    fun searching_offers_restart_and_guidance() {
        val state = GameState(phase = Phase.SEARCHING, facing = false)
        val card = cardFor(state)
        assertEquals(CardButton.RESTART, card.button)
        assertTrue(card.hint.isNotBlank())
    }

    @Test
    fun armed_tells_the_player_to_pinch_the_picture() {
        val card = cardFor(GameState(phase = Phase.ARMED))
        assertEquals("Pinch to lock.", card.headline)
    }

    @Test
    fun solving_the_first_level_offers_the_next_one() {
        val state = GameState(levelIndex = 0, phase = Phase.SOLVED)
        assertEquals(CardButton.NEXT, cardFor(state).button)
    }

    @Test
    fun solving_the_last_level_offers_to_play_again() {
        val state = GameState(levelIndex = Levels.all.lastIndex, phase = Phase.SOLVED)
        assertEquals(CardButton.PLAY_AGAIN, cardFor(state).button)
    }

    @Test
    fun the_second_level_intro_points_the_player_to_the_right() {
        val card = cardFor(GameState(levelIndex = 1, phase = Phase.INTRO))
        assertTrue(card.hint.contains("right"))
    }

    @Test
    fun guidance_in_searching_uses_the_distance_to_the_marker() {
        val state = GameState(phase = Phase.SEARCHING, eye = Vec3(0f, 1.65f, 0f), facing = false)
        assertTrue(cardFor(state).hint.contains("m away"))
    }
}
