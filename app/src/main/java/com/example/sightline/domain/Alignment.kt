package com.example.sightline.domain

/** Largest wall-space distance (metres) between where a shard appears and its slot, still counted as aligned. */
const val ALIGN_THRESHOLD = 0.12f

/** Distance on the wall between the apparent shard position and its slot, or null if it has no projection. */
fun alignmentError(eye: Vec3, shard: Vec3, plane: Plane, slot: Vec2): Float? =
    apparentOnWall(eye, shard, plane)?.let { (it - slot).length() }

fun isAligned(error: Float?): Boolean = error != null && error <= ALIGN_THRESHOLD
