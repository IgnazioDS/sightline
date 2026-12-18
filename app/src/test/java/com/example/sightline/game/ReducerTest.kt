package com.example.sightline.game

import com.example.sightline.domain.Level1
import com.example.sightline.domain.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Test

class ReducerTest {
    private val start = GameState()

    private fun afterIntro(state: GameState): GameState =
        reduce(state, GameEvent.Tick(INTRO_SECONDS + 0.1f))

    @Test
    fun new_game_starts_in_intro_at_the_start_eye() {
        assertEquals(Phase.INTRO, start.phase)
        assertEquals(Level1.startEye, start.eye)
    }

    @Test
    fun intro_holds_until_its_timer_runs_out() {
        val next = reduce(start, GameEvent.Tick(INTRO_SECONDS - 0.5f))
        assertEquals(Phase.INTRO, next.phase)
    }

    @Test
    fun intro_moves_to_searching_when_the_timer_runs_out() {
        assertEquals(Phase.SEARCHING, afterIntro(start).phase)
    }

    @Test
    fun select_while_searching_is_a_no_op_that_counts_a_rejection() {
        val searching = afterIntro(start)
        val next = reduce(searching, GameEvent.Select)
        assertEquals(Phase.SEARCHING, next.phase)
        assertEquals(1, next.rejectedSelects)
    }

    @Test
    fun standing_at_the_solution_arms_the_level() {
        val searching = afterIntro(start)
        val armed = reduce(searching, GameEvent.HeadMoved(Level1.eye))
        assertEquals(Phase.ARMED, armed.phase)
        assertEquals(Level1.pieces.size, armed.alignedCount)
    }

    @Test
    fun walking_away_disarms_the_level() {
        val armed = reduce(afterIntro(start), GameEvent.HeadMoved(Level1.eye))
        val away = reduce(armed, GameEvent.HeadMoved(Level1.startEye))
        assertEquals(Phase.SEARCHING, away.phase)
    }

    @Test
    fun select_while_armed_solves_the_level() {
        val armed = reduce(afterIntro(start), GameEvent.HeadMoved(Level1.eye))
        assertEquals(Phase.SOLVED, reduce(armed, GameEvent.Select).phase)
    }

    @Test
    fun solved_state_ignores_further_head_movement() {
        val solved = reduce(
            reduce(afterIntro(start), GameEvent.HeadMoved(Level1.eye)),
            GameEvent.Select,
        )
        val after = reduce(solved, GameEvent.HeadMoved(Level1.startEye))
        assertEquals(Phase.SOLVED, after.phase)
    }

    @Test
    fun restart_returns_to_intro_and_keeps_the_eye() {
        val solved = reduce(
            reduce(afterIntro(start), GameEvent.HeadMoved(Level1.eye)),
            GameEvent.Select,
        )
        val restarted = reduce(solved, GameEvent.Restart)
        assertEquals(Phase.INTRO, restarted.phase)
        assertEquals(Level1.eye, restarted.eye)
    }

    @Test
    fun reduce_never_changes_the_previous_state() {
        val before = afterIntro(start)
        val after = reduce(before, GameEvent.HeadMoved(Level1.eye))
        assertNotSame(before, after)
        assertEquals(Phase.SEARCHING, before.phase)
        assertEquals(Level1.startEye, before.eye)
    }

    @Test
    fun full_path_from_intro_to_solved() {
        val events = listOf(
            GameEvent.Tick(INTRO_SECONDS + 0.1f),
            GameEvent.HeadMoved(Vec3(0.2f, 1.6f, 0f)),
            GameEvent.HeadMoved(Level1.eye),
            GameEvent.Tick(1f),
            GameEvent.Select,
        )
        val final = events.fold(start) { state, event -> reduce(state, event) }
        assertEquals(Phase.SOLVED, final.phase)
        assertTrue(final.rejectedSelects == 0)
    }
}
