package com.example.sightline.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PieceScaleTest {
    @Test
    fun atTheStartAPieceKeepsItsDepthFactor() {
        assertEquals(0.6f, pieceScale(0.6f, 0f), 1e-6f)
    }

    @Test
    fun onceSettledAPieceIsFullSize() {
        assertEquals(1f, pieceScale(0.6f, 1f), 1e-6f)
    }

    @Test
    fun progressIsClampedToZeroToOne() {
        assertEquals(0.6f, pieceScale(0.6f, -1f), 1e-6f)
        assertEquals(1f, pieceScale(0.6f, 3f), 1e-6f)
    }
}
