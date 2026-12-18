package com.example.sightline.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PlacementTest {
    private val start = Vec3(1f, 2f, 3f)

    @Test
    fun floating_position_is_start_plus_drift() {
        assertEquals(start + driftOffset(2, 1.5f), floatingPosition(2, 1.5f, start))
    }

    @Test
    fun slot_world_position_sits_on_the_wall_plane() {
        val slot = Vec2(0.5f, -0.25f)
        assertEquals(Vec3(0.5f, 1.25f, -2.2f), slotWorldPosition(Levels.bird.plane, slot))
    }

    @Test
    fun lerp_clamps_progress() {
        val a = Vec3(0f, 0f, 0f)
        val b = Vec3(2f, 0f, 0f)
        assertEquals(a, lerp(a, b, -1f))
        assertEquals(b, lerp(a, b, 3f))
        assertEquals(Vec3(1f, 0f, 0f), lerp(a, b, 0.5f))
    }

    @Test
    fun settle_progress_is_zero_before_solve_and_one_after_settle_time() {
        assertEquals(0f, settleProgress(null, 10f), 0f)
        assertEquals(0.5f, settleProgress(4f, 4f + SETTLE_SECONDS / 2), 1e-5f)
        assertEquals(1f, settleProgress(4f, 4f + SETTLE_SECONDS), 1e-5f)
    }
}
