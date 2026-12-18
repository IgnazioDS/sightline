package com.example.sightline.domain

import kotlin.math.abs
import kotlin.math.atan2

/** How far the head may be turned away from the picture and still count as facing it, in degrees. */
const val FACING_TOLERANCE_DEG = 30f

/**
 * Turn, in degrees, from the horizontal direction [forward] to the direction from [eye] toward [target].
 * Positive means the target is to the right of where the head faces; negative means to the left.
 */
fun signedTurnDegrees(forward: Vec3, eye: Vec3, target: Vec3): Float {
    val tx = target.x - eye.x
    val tz = target.z - eye.z
    val cross = forward.x * tz - forward.z * tx
    val dot = forward.x * tx + forward.z * tz
    return Math.toDegrees(atan2(cross, dot).toDouble()).toFloat()
}

fun isFacing(turnDegrees: Float): Boolean = abs(turnDegrees) <= FACING_TOLERANCE_DEG
