package com.example.sightline.domain

import org.junit.Assert.assertEquals
import org.junit.Test

private const val EPS = 1e-4f

class RoomTest {
    private val forward = Vec3(0f, 0f, -1f)
    private val right = Vec3(1f, 0f, 0f)

    @Test
    fun startingFacingForwardNeedsNoTurn() {
        val calibration = Calibration.fromFirstPose(position = Vec3(3f, 1.4f, 2f), forward = forward)
        assertEquals(0f, calibration.turn, EPS)
    }

    @Test
    fun firstPoseMapsOntoTheRoomStartEye() {
        val first = Vec3(3f, 1.4f, 2f)
        val calibration = Calibration.fromFirstPose(position = first, forward = forward)
        assertVec(ROOM_START_EYE, calibration.toRoom(first))
    }

    @Test
    fun walkingForwardFromTheStartMovesTowardMinusZ() {
        val first = Vec3(3f, 1.4f, 2f)
        val calibration = Calibration.fromFirstPose(position = first, forward = forward)
        val walked = calibration.toRoom(Vec3(3f, 1.4f, 1f))
        assertVec(Vec3(0f, ROOM_START_EYE.y, -1f), walked)
    }

    @Test
    fun startingFacingRightCountsAsFacingForwardInTheRoom() {
        // The player starts facing the side, then turns to face forward: the room still sees -Z as forward.
        val calibration = Calibration.fromFirstPose(position = Vec3(0f, 1.6f, 0f), forward = right)
        assertVec(Vec3(0f, 0f, -1f), calibration.toRoomDirection(right))
    }

    @Test
    fun aStartFacingForwardLeavesRightAsRight() {
        val calibration = Calibration.fromFirstPose(position = Vec3(0f, 1.6f, 0f), forward = forward)
        assertVec(right, calibration.toRoomDirection(right))
    }

    private fun assertVec(expected: Vec3, actual: Vec3) {
        assertEquals(expected.x, actual.x, EPS)
        assertEquals(expected.y, actual.y, EPS)
        assertEquals(expected.z, actual.z, EPS)
    }
}
