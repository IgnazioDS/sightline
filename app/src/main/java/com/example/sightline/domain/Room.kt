package com.example.sightline.domain

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/** Where the head starts in room coordinates, in metres. Levels are defined relative to this point. */
val ROOM_START_EYE = Vec3(0f, 1.65f, 0f)

/** Head position and unit forward direction, as the headset reports them (tracking frame). */
data class HeadPose(val position: Vec3, val forward: Vec3)

/**
 * Maps headset poses into room coordinates. The first pose becomes the start: its position maps to
 * [ROOM_START_EYE] and its facing maps to -Z. So the levels do not depend on where the tracking origin is.
 */
data class Calibration(val anchor: Vec3, val turn: Float) {
    fun toRoom(position: Vec3): Vec3 = ROOM_START_EYE + turnAboutY(position - anchor, turn)

    fun toRoomDirection(direction: Vec3): Vec3 = turnAboutY(direction, turn)

    companion object {
        fun fromFirstPose(position: Vec3, forward: Vec3): Calibration =
            Calibration(anchor = position, turn = atan2(forward.x, -forward.z))
    }
}

/** Rotates [v] about the vertical axis by [angle] radians, so that +angle turns -Z toward +X. */
fun turnAboutY(v: Vec3, angle: Float): Vec3 {
    val c = cos(angle)
    val s = sin(angle)
    return Vec3(v.x * c + v.z * s, v.y, -v.x * s + v.z * c)
}
