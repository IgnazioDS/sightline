package com.example.sightline.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectionTest {
    private val tolerance = 1e-4f

    @Test
    fun ray_from_bird_spot_lands_exactly_on_every_slot() {
        Levels.bird.slots.zip(Levels.bird.shardStarts).forEach { (slot, shard) ->
            val apparent = apparentOnWall(Levels.bird.spot, shard, Levels.bird.plane)
            assertEquals(slot.x, apparent!!.x, tolerance)
            assertEquals(slot.y, apparent.y, tolerance)
        }
    }

    @Test
    fun start_eye_does_not_solve_the_bird() {
        val errors = Levels.bird.slots.zip(Levels.bird.shardStarts).map { (slot, shard) ->
            alignmentError(ROOM_START_EYE, shard, Levels.bird.plane, slot)!!
        }
        assertTrue("at least one shard must be misaligned from the start eye", errors.any { it > ALIGN_THRESHOLD })
    }

    @Test
    fun shard_behind_the_eye_has_no_projection() {
        val eye = Vec3(0f, 1.6f, 0f)
        val behind = Vec3(0f, 1.6f, 0.5f)
        assertNull(apparentOnWall(eye, behind, Levels.bird.plane))
    }

    @Test
    fun shard_at_the_eye_depth_has_no_projection() {
        val eye = Vec3(0f, 1.6f, -1f)
        val sameDepth = Vec3(0.3f, 1.6f, -1f)
        assertNull(apparentOnWall(eye, sameDepth, Levels.bird.plane))
    }

    @Test
    fun wall_point_projects_to_itself_when_shard_is_on_the_wall() {
        val onWall = Vec3(0.2f, 1.8f, Levels.bird.plane.coord)
        val apparent = apparentOnWall(ROOM_START_EYE, onWall, Levels.bird.plane)
        assertEquals(0.2f, apparent!!.x, tolerance)
        assertEquals(0.3f, apparent.y, tolerance)
    }
}
