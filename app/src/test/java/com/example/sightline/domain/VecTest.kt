package com.example.sightline.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class VecTest {
    private val tolerance = 1e-5f

    @Test
    fun addAndSubtractComponentwise() {
        val a = Vec3(1f, 2f, 3f)
        val b = Vec3(0.5f, -1f, 4f)
        assertEquals(Vec3(1.5f, 1f, 7f), a + b)
        assertEquals(Vec3(0.5f, 3f, -1f), a - b)
    }

    @Test
    fun scaleMultipliesEveryComponent() {
        assertEquals(Vec3(2f, -4f, 0f), Vec3(1f, -2f, 0f) * 2f)
    }

    @Test
    fun lengthOfThreeFourFiveTriangleIsFive() {
        assertEquals(5f, Vec3(3f, 4f, 0f).length(), tolerance)
        assertEquals(5f, Vec2(3f, 4f).length(), tolerance)
    }

    @Test
    fun vec2MinusGivesOffset() {
        assertEquals(Vec2(-1f, 2f), Vec2(1f, 1f) - Vec2(2f, -1f))
    }
}
