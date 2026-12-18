package com.example.sightline.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val EPS = 0.01f

class FacingTest {
    private val eye = Vec3(0f, 1.65f, 0f)
    private val forward = Vec3(0f, 0f, -1f)

    @Test
    fun targetStraightAheadIsZeroTurn() {
        assertEquals(0f, signedTurnDegrees(forward, eye, Vec3(0f, 1.5f, -2f)), EPS)
    }

    @Test
    fun targetToTheRightIsPositive() {
        assertEquals(90f, signedTurnDegrees(forward, eye, Vec3(2f, 1.5f, 0f)), EPS)
    }

    @Test
    fun targetToTheLeftIsNegative() {
        assertEquals(-90f, signedTurnDegrees(forward, eye, Vec3(-2f, 1.5f, 0f)), EPS)
    }

    @Test
    fun levelOneSpotIsAboutTwentyTwoDegreesFromThePicture() {
        val spot = Vec3(0.8f, 1.65f, -0.2f)
        val centre = Vec3(0f, 1.5f, -2.2f)
        val turn = signedTurnDegrees(forward, spot, centre)
        assertEquals(-21.8f, turn, 0.2f)
    }

    @Test
    fun facingWithinToleranceCounts() {
        assertTrue(isFacing(turnDegrees = 25f))
        assertTrue(isFacing(turnDegrees = -FACING_TOLERANCE_DEG))
    }

    @Test
    fun facingPastToleranceDoesNotCount() {
        assertFalse(isFacing(turnDegrees = 35f))
    }
}
