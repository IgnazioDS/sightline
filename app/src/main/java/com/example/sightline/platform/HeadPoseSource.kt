package com.example.sightline.platform

import com.example.sightline.domain.HeadPose
import com.example.sightline.domain.Vec3
import com.example.sightline.domain.horizontalForward
import com.example.sightline.domain.isTrackedPosition
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.tracking.hmd.HMDTrackingProvider

/**
 * Reads the headset pose in the scene frame: the frame the pictures are placed in. Converting through the scene's
 * own origin keeps the game logic and the drawn picture in step, wherever the system placed the scene.
 */
class HeadPoseSource {
    private val provider = HMDTrackingProvider()

    @Volatile
    private var scene: Entity? = null

    fun start() {
        provider.start()
    }

    fun stop() {
        provider.stop()
        scene = null
    }

    /** The origin of the frame the pictures are placed in. No pose is read until it is set. */
    fun useScene(origin: Entity?) {
        scene = origin
    }

    /**
     * Latest head pose in the scene frame. Null before the scene exists, before the tracker's first real sample,
     * and while the head points straight up or down, because then there is no horizontal direction to read.
     */
    fun latestPose(): HeadPose? {
        val origin = scene ?: return null
        val pose = provider.latestData?.hmdPose ?: return null
        val world = pose.position
        if (!isTrackedPosition(Vec3(world.x, world.y, world.z))) return null
        val position = origin.convertPositionFrom(world, null)
        val rotation = origin.convertRotationFrom(pose.rotation, null)
        val forward = horizontalForward(rotation.x, rotation.y, rotation.z, rotation.w) ?: return null
        return HeadPose(position = Vec3(position.x, position.y, position.z), forward = forward)
    }
}
