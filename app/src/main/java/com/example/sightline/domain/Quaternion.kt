package com.example.sightline.domain

import kotlin.math.sqrt

private const val MIN_HORIZONTAL_LENGTH = 1e-3f

/**
 * Unit direction the head faces, flattened onto the floor plane. Null when the head points straight up or down,
 * because then there is no horizontal direction to turn toward.
 */
fun horizontalForward(x: Float, y: Float, z: Float, w: Float): Vec3? {
    val f = rotate(x, y, z, w, Vec3(0f, 0f, -1f))
    val length = sqrt(f.x * f.x + f.z * f.z)
    if (length < MIN_HORIZONTAL_LENGTH) return null
    return Vec3(f.x / length, 0f, f.z / length)
}

/**
 * Rotates [v] by the unit quaternion (x, y, z, w), the same rotation the headset reports for its pose.
 * Uses v' = v + w*t + q x t, where t = 2 * (q x v).
 */
fun rotate(x: Float, y: Float, z: Float, w: Float, v: Vec3): Vec3 {
    val tx = 2f * (y * v.z - z * v.y)
    val ty = 2f * (z * v.x - x * v.z)
    val tz = 2f * (x * v.y - y * v.x)
    return Vec3(
        v.x + w * tx + (y * tz - z * ty),
        v.y + w * ty + (z * tx - x * tz),
        v.z + w * tz + (x * ty - y * tx),
    )
}
