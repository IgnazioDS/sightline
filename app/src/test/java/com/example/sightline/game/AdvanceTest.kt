package com.example.sightline.game

import com.example.sightline.domain.HeadPose
import com.example.sightline.domain.ROOM_START_EYE
import com.example.sightline.domain.Vec3
import org.junit.Assert.assertEquals
import org.junit.Test

class AdvanceTest {
    private val forward = Vec3(0f, 0f, -1f)

    @Test
    fun a_frame_without_a_pose_only_moves_time() {
        val before = GameState()
        val after = advance(before, deltaSeconds = 0.5f, pose = null)
        assertEquals(0.5f, after.seconds, 1e-6f)
        assertEquals(before.calibration, after.calibration)
    }

    @Test
    fun a_frame_with_a_pose_applies_both_time_and_position() {
        val after = advance(GameState(), deltaSeconds = 0.25f, pose = HeadPose(ROOM_START_EYE, forward))
        assertEquals(0.25f, after.seconds, 1e-6f)
        assertEquals(ROOM_START_EYE, after.eye)
    }
}
