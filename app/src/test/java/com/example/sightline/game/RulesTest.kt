package com.example.sightline.game

import com.example.sightline.domain.Level1
import com.example.sightline.domain.Vec3
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RulesTest {
    @Test
    fun all_eight_shards_align_from_the_solution_eye() {
        assertTrue(allAligned(alignedFlags(Level1.eye, 0f)))
    }

    @Test
    fun all_eight_shards_still_align_at_every_drift_phase() {
        for (step in 0 until 200) {
            assertTrue(allAligned(alignedFlags(Level1.eye, step * 0.1f)))
        }
    }

    @Test
    fun no_shard_aligns_from_the_start_eye_as_a_whole() {
        assertFalse(allAligned(alignedFlags(Level1.startEye, 0f)))
    }

    @Test
    fun a_head_ten_centimetres_off_in_height_or_sideways_still_arms() {
        val offsets = listOf(
            Vec3(0f, 0.10f, 0f), Vec3(0f, -0.10f, 0f),
            Vec3(0.10f, 0f, 0f), Vec3(-0.10f, 0f, 0f),
            Vec3(0f, 0f, 0.10f), Vec3(0f, 0f, -0.10f),
        )
        offsets.forEach { offset ->
            for (step in 0 until 100) {
                val flags = alignedFlags(Level1.eye + offset, step * 0.2f)
                assertTrue("offset $offset at step $step", allAligned(flags))
            }
        }
    }

    @Test
    fun empty_flags_are_never_armed() {
        assertFalse(allAligned(emptyList()))
    }

    @Test
    fun one_missing_shard_blocks_the_arm() {
        val flags = List(Level1.pieces.size) { true }.toMutableList().also { it[3] = false }
        assertFalse(allAligned(flags))
    }
}
