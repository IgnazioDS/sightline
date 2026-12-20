package com.example.sightline.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val EPS = 1e-4f

class RoomTest {
    @Test
    fun aPlayerAtTheDesignedEyeHeightNeedsNoLift() {
        val calibration = Calibration.fromFirstPose(Vec3(3f, ROOM_START_EYE.y, 2f))
        assertEquals(0f, calibration.lift, EPS)
    }

    @Test
    fun aTallerPlayerLiftsThePictureByTheDifference() {
        // The PICO Emulator's eye is 1.866 m above the floor: 0.216 m above the designed 1.65 m.
        val calibration = Calibration.fromFirstPose(Vec3(0f, 1.866f, -0.256f))
        assertEquals(0.216f, calibration.lift, EPS)
    }

    @Test
    fun aShorterPlayerLowersThePicture() {
        val calibration = Calibration.fromFirstPose(Vec3(0f, 1.25f, 0f))
        assertEquals(-0.4f, calibration.lift, EPS)
    }

    @Test
    fun theFirstPoseSeesTheDesignedEyeHeight() {
        val first = Vec3(0f, 1.866f, -0.256f)
        val calibration = Calibration.fromFirstPose(first)
        assertEquals(ROOM_START_EYE.y, calibration.toRoom(first).y, EPS)
    }

    @Test
    fun walkingKeepsTheSceneFrameAcrossTheFloor() {
        // The pose is already in the frame the pictures are drawn in, so only height is adjusted.
        val calibration = Calibration(lift = 0.216f)
        assertVec(Vec3(0.8f, 1.65f, -0.2f), calibration.toRoom(Vec3(0.8f, 1.866f, -0.2f)))
    }

    @Test
    fun liftedRaisesOnlyTheHeight() {
        assertVec(Vec3(0.8f, 1.716f, -2.2f), Vec3(0.8f, 1.5f, -2.2f).lifted(0.216f))
    }

    @Test
    fun theTrackerOriginIsNotATrackedHead() {
        // Before its first real sample the tracker reports exactly the origin.
        assertFalse(isTrackedPosition(Vec3(0f, 0f, 0f)))
        assertFalse(isTrackedPosition(Vec3(-0f, 0f, -0f)))
    }

    @Test
    fun aPositionThatIsNotANumberIsNotATrackedHead() {
        assertFalse(isTrackedPosition(Vec3(Float.NaN, 1.6f, 0f)))
        assertFalse(isTrackedPosition(Vec3(0f, Float.POSITIVE_INFINITY, 0f)))
    }

    @Test
    fun anyOtherPositionIsATrackedHead() {
        assertTrue(isTrackedPosition(Vec3(0f, 1.866f, 0f)))
        assertTrue(isTrackedPosition(Vec3(0f, 0f, 0.001f)))
    }

    private fun assertVec(expected: Vec3, actual: Vec3) {
        assertEquals(expected.x, actual.x, EPS)
        assertEquals(expected.y, actual.y, EPS)
        assertEquals(expected.z, actual.z, EPS)
    }
}
