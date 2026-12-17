package com.example.sightline.domain

import kotlin.math.sqrt

data class Vec2(val x: Float, val y: Float) {
    operator fun minus(other: Vec2): Vec2 = Vec2(x - other.x, y - other.y)

    fun length(): Float = sqrt(x * x + y * y)
}

data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(other: Vec3): Vec3 = Vec3(x + other.x, y + other.y, z + other.z)

    operator fun minus(other: Vec3): Vec3 = Vec3(x - other.x, y - other.y, z - other.z)

    operator fun times(scale: Float): Vec3 = Vec3(x * scale, y * scale, z * scale)

    fun length(): Float = sqrt(x * x + y * y + z * z)
}
