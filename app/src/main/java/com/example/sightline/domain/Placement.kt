package com.example.sightline.domain

/** Seconds the shards take to settle onto the wall after the solution. */
const val SETTLE_SECONDS = 0.6f

/** Where shard [index] sits in the room, drifting, before it settles onto the wall. */
fun floatingPosition(index: Int, seconds: Float, start: Vec3): Vec3 = start + driftOffset(index, seconds)

/** The wall position of shard [index], in room coordinates. */
fun slotWorldPosition(plane: Plane, slot: Vec2): Vec3 = when (plane.axis) {
    Axis.Z -> Vec3(plane.centre.x + slot.x, plane.centre.y + slot.y, plane.coord)
    Axis.X -> Vec3(plane.coord, plane.centre.y + slot.y, plane.centre.z + slot.x)
}

/** Linear blend from [from] to [to]. [progress] is clamped to 0..1. */
fun lerp(from: Vec3, to: Vec3, progress: Float): Vec3 {
    val t = progress.coerceIn(0f, 1f)
    return from + (to - from) * t
}

/** 0 before the solve, rising to 1 over [SETTLE_SECONDS] after it. */
fun settleProgress(solvedAt: Float?, now: Float): Float =
    if (solvedAt == null) 0f else (now - solvedAt) / SETTLE_SECONDS

/** Uniform scale of a piece: its depth factor [lambda] before the solve, growing to 1 (full size on the wall). */
fun pieceScale(lambda: Float, settle: Float): Float = lambda + (1f - lambda) * settle.coerceIn(0f, 1f)
