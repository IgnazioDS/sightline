package com.example.sightline.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.math.sqrt

private const val EPS = 1e-4f
private val HALF_SQRT2 = (sqrt(2.0) / 2.0).toFloat()

class QuaternionTest {
    @Test
    fun identityLeavesDirectionsUnchanged() {
        val forward = Vec3(0f, 0f, -1f)
        assertVec(forward, rotate(0f, 0f, 0f, 1f, forward))
    }

    @Test
    fun quarterTurnToTheLeftAboutYTurnsForwardToMinusX() {
        // Right-handed 90 degrees about +Y: forward (-Z) becomes -X, which is the viewer's left.
        val turned = rotate(0f, HALF_SQRT2, 0f, HALF_SQRT2, Vec3(0f, 0f, -1f))
        assertVec(Vec3(-1f, 0f, 0f), turned)
    }

    @Test
    fun quarterTurnToTheRightAboutYTurnsForwardToPlusX() {
        val turned = rotate(0f, -HALF_SQRT2, 0f, HALF_SQRT2, Vec3(0f, 0f, -1f))
        assertVec(Vec3(1f, 0f, 0f), turned)
    }

    @Test
    fun aHeadLookingStraightUpHasNoHorizontalDirection() {
        // A quarter turn about +X tips the gaze from -Z straight up to +Y.
        assertNull(horizontalForward(HALF_SQRT2, 0f, 0f, HALF_SQRT2))
    }

    @Test
    fun tiltingUpKeepsTheHorizontalDirection() {
        // 30 degrees up about +X: the gaze rises, but its floor-plane direction is still -Z.
        val flattened = horizontalForward(0.258819f, 0f, 0f, 0.965926f)
        assertVec(Vec3(0f, 0f, -1f), flattened!!)
    }

    private fun assertVec(expected: Vec3, actual: Vec3) {
        assertEquals(expected.x, actual.x, EPS)
        assertEquals(expected.y, actual.y, EPS)
        assertEquals(expected.z, actual.z, EPS)
    }
}
