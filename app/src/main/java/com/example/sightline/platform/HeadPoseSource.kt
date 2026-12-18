package com.example.sightline.platform

import com.example.sightline.domain.HeadPose
import com.example.sightline.domain.Vec3
import com.example.sightline.domain.horizontalForward
import com.pico.spatial.tracking.hmd.HMDTrackingProvider

/** Reads the headset pose: where the head is and which way it faces. Both drive the level. */
class HeadPoseSource {
    private val provider = HMDTrackingProvider()

    fun start() {
        provider.start()
    }

    fun stop() {
        provider.stop()
    }

    /**
     * Latest head pose in the tracking frame. Null before the first sample, and while the head points straight
     * up or down, because then there is no horizontal direction to read.
     */
    fun latestPose(): HeadPose? {
        val pose = provider.latestData?.hmdPose ?: return null
        val position = pose.position
        val rotation = pose.rotation
        val forward = horizontalForward(rotation.x, rotation.y, rotation.z, rotation.w) ?: return null
        return HeadPose(position = Vec3(position.x, position.y, position.z), forward = forward)
    }
}
