package com.example.sightline.domain

import org.junit.Assert.assertTrue
import org.junit.Test

class BirdTest {
    @Test
    fun levelOneHasTwelveToTwentyPieces() {
        assertTrue(Levels.bird.pieces.size in 12..20)
    }

    @Test
    fun outlineIsCentredOnTheWall() {
        val minU = BIRD_OUTLINE.minOf { it.x }
        val maxU = BIRD_OUTLINE.maxOf { it.x }
        val minV = BIRD_OUTLINE.minOf { it.y }
        val maxV = BIRD_OUTLINE.maxOf { it.y }
        assertTrue(kotlin.math.abs((minU + maxU) / 2f) < 0.01f)
        assertTrue(kotlin.math.abs((minV + maxV) / 2f) < 0.01f)
    }

    @Test
    fun outlineFitsTheBackdrop() {
        assertTrue(BIRD_OUTLINE.all { kotlin.math.abs(it.x) <= BACKDROP_HALF_WIDTH })
        assertTrue(BIRD_OUTLINE.all { kotlin.math.abs(it.y) <= BACKDROP_HALF_HEIGHT })
    }
}
