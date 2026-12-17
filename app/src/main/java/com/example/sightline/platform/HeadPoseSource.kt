package com.example.sightline.platform

import com.example.sightline.domain.Vec3
import com.pico.spatial.tracking.hmd.HMDTrackingProvider

/** Reads the headset position. The only input the level uses for alignment. */
class HeadPoseSource {
    private val provider = HMDTrackingProvider()

    fun start() {
        provider.start()
    }

    fun stop() {
        provider.stop()
    }

    /** Latest head position in room coordinates, or null before the first sample. */
    fun latestEye(): Vec3? {
        val position = provider.latestData?.hmdPose?.position ?: return null
        return Vec3(position.x, position.y, position.z)
    }
}
