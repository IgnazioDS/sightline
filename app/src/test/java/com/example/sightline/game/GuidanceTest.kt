package com.example.sightline.game

import com.example.sightline.domain.Levels
import com.example.sightline.domain.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GuidanceTest {
    private val spot = Levels.bird.spot

    @Test
    fun far_from_the_marker_gives_the_distance_in_metres() {
        // The start is about 0.82 m from the bird spot.
        val state = GameState(phase = Phase.SEARCHING, eye = Vec3(0f, 1.65f, 0f), facing = false)
        assertEquals("Walk to the marker, 0.8 m away.", guidanceFor(state))
    }

    @Test
    fun on_the_marker_but_facing_away_says_which_way_to_turn() {
        // Facing +Z (away from the picture); the picture is to the viewer's right.
        val right = GameState(phase = Phase.SEARCHING, eye = spot, forward = Vec3(0f, 0f, 1f), facing = false)
        assertEquals("Turn right to face the picture.", guidanceFor(right))

        // Facing -X: the picture is now to the viewer's left.
        val left = right.copy(forward = Vec3(1f, 0f, 0f))
        assertEquals("Turn left to face the picture.", guidanceFor(left))
    }

    @Test
    fun on_the_marker_and_facing_asks_for_small_adjustments() {
        val state = GameState(
            phase = Phase.SEARCHING,
            eye = spot,
            forward = Vec3(-0.37f, 0f, -0.93f),
            facing = true,
            aligned = List(17) { it < 5 },
        )
        assertTrue(guidanceFor(state).startsWith("5 of 17 shards lined up"))
    }

    @Test
    fun the_distance_is_written_with_a_dot_regardless_of_locale() {
        val state = GameState(phase = Phase.SEARCHING, eye = Vec3(0f, 1.65f, -1.5f), facing = false)
        assertTrue(guidanceFor(state).endsWith("1.5 m away."))
    }
}
