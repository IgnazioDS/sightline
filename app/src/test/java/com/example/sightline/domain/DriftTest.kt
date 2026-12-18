package com.example.sightline.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DriftTest {
    @Test
    fun drift_is_deterministic_for_same_index_and_time() {
        assertEquals(driftOffset(3, 12.5f), driftOffset(3, 12.5f))
    }

    @Test
    fun drift_never_exceeds_its_amplitude() {
        for (index in 0 until 8) {
            for (step in 0 until 400) {
                val offset = driftOffset(index, step * 0.05f)
                assertTrue(kotlin.math.abs(offset.y) <= DRIFT_AMPLITUDE + 1e-6f)
                assertEquals(0f, offset.x, 0f)
                assertEquals(0f, offset.z, 0f)
            }
        }
    }

    @Test
    fun different_shards_drift_out_of_step() {
        assertNotEquals(driftOffset(0, 1f).y, driftOffset(4, 1f).y, 1e-6f)
    }

    @Test
    fun drift_alone_keeps_an_exact_solution_within_threshold() {
        // Worst case: the shard with the smallest lambda, drifting full amplitude.
        val worstScale = 1f / Levels.bird.lambdas.min()
        assertTrue(DRIFT_AMPLITUDE * worstScale < ALIGN_THRESHOLD)
    }
}
