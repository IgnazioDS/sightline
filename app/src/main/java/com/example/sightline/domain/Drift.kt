package com.example.sightline.domain

import kotlin.math.PI
import kotlin.math.sin

const val DRIFT_AMPLITUDE = 0.02f
private const val DRIFT_HZ = 0.15f
private const val PHASE_STEP = 0.7f

/** Vertical bob of a shard. Pure function of its index and the time, so it is deterministic. */
fun driftOffset(index: Int, seconds: Float): Vec3 {
    val phase = index * PHASE_STEP
    val y = DRIFT_AMPLITUDE * sin(2.0 * PI * DRIFT_HZ * seconds + phase).toFloat()
    return Vec3(0f, y, 0f)
}
