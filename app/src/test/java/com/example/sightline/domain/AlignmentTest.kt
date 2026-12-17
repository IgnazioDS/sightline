package com.example.sightline.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AlignmentTest {
    @Test
    fun error_at_threshold_counts_as_aligned() {
        assertTrue(isAligned(ALIGN_THRESHOLD))
    }

    @Test
    fun error_just_above_threshold_is_not_aligned() {
        assertFalse(isAligned(0.1201f))
    }

    @Test
    fun missing_projection_is_not_aligned() {
        assertFalse(isAligned(null))
    }
}
