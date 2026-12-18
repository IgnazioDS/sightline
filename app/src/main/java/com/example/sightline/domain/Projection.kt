package com.example.sightline.domain

import kotlin.math.abs

private const val PARALLEL_EPSILON = 1e-6f

/** The bird uses the Z axis (a wall at a fixed depth); the fish uses X. */
enum class Axis { X, Z }

/** A flat wall. [coord] is its position on [axis]; [centre] is the middle of the figure on it. */
data class Plane(val axis: Axis, val coord: Float, val centre: Vec3)

private fun Vec3.component(axis: Axis): Float = when (axis) {
    Axis.X -> x
    Axis.Z -> z
}

/**
 * Where the ray from [eye] through [shard] meets [plane], in wall coordinates (u, v).
 * Returns null when the shard is not in front of the eye, or the ray never reaches the wall.
 */
fun apparentOnWall(eye: Vec3, shard: Vec3, plane: Plane): Vec2? {
    val eyeDepth = eye.component(plane.axis)
    val shardDepth = shard.component(plane.axis)
    val span = shardDepth - eyeDepth
    if (abs(span) < PARALLEL_EPSILON) return null
    val t = (plane.coord - eyeDepth) / span
    if (t <= 0f) return null
    val hit = eye + (shard - eye) * t
    return when (plane.axis) {
        Axis.Z -> Vec2(hit.x - plane.centre.x, hit.y - plane.centre.y)
        Axis.X -> Vec2(hit.z - plane.centre.z, hit.y - plane.centre.y)
    }
}
