package com.example.sightline.game

import org.junit.Assert.assertEquals
import org.junit.Test

class FeedbackTest {
    private val searching = GameState(phase = Phase.SEARCHING, aligned = List(8) { false })

    @Test
    fun a_new_aligned_shard_makes_a_tick() {
        val next = searching.copy(aligned = List(8) { it == 0 })
        assertEquals(listOf(Cue.TICK), cuesFor(searching, next))
    }

    @Test
    fun losing_alignment_makes_no_sound() {
        val before = searching.copy(aligned = List(8) { it < 2 })
        val after = searching.copy(aligned = List(8) { it < 1 })
        assertEquals(emptyList<Cue>(), cuesFor(before, after))
    }

    @Test
    fun a_rejected_pinch_makes_a_miss_sound() {
        val next = searching.copy(rejectedSelects = 1)
        assertEquals(listOf(Cue.MISS), cuesFor(searching, next))
    }

    @Test
    fun solving_makes_a_chime_once() {
        val armed = searching.copy(phase = Phase.ARMED)
        val solved = armed.copy(phase = Phase.SOLVED)
        assertEquals(listOf(Cue.CHIME), cuesFor(armed, solved))
        assertEquals(emptyList<Cue>(), cuesFor(solved, solved))
    }
}
