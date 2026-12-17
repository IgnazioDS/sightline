package com.example.sightline.domain

/** Level 1 layout, in metres, room frame: floor origin, +Y up, forward is -Z. */
object Level1 {
    val plane = Plane(Axis.Z, -2.2f, Vec3(0f, 1.5f, -2.2f))

    /** The solution: where the player must stand, at a typical standing head height. */
    val eye = Vec3(0.8f, 1.65f, -0.2f)

    /** Where the head starts, as measured in the spike (about 1.65 m). */
    val startEye = Vec3(0f, 1.65f, 0f)

    /** Figure slots on the wall, in wall coordinates (u, v). */
    val slots: List<Vec2> = listOf(
        Vec2(0.00f, 0.50f),
        Vec2(0.28f, 0.22f),
        Vec2(0.48f, -0.12f),
        Vec2(0.22f, -0.42f),
        Vec2(-0.22f, -0.42f),
        Vec2(-0.48f, -0.12f),
        Vec2(-0.28f, 0.22f),
        Vec2(0.00f, 0.10f),
    )

    /**
     * Position of each shard along the ray from [eye] to its slot (0 = at the eye, 1 = on the wall).
     * Kept between 0.6 and 0.74 so that a head 10 cm off the solution height moves the picture
     * by at most about 6.7 cm, which keeps the alignment threshold forgiving.
     */
    val lambdas: List<Float> = listOf(0.60f, 0.70f, 0.66f, 0.74f, 0.68f, 0.62f, 0.72f, 0.64f)

    val shardStarts: List<Vec3> = slots.zip(lambdas).map { (slot, lambda) ->
        val target = Vec3(slot.x, plane.centre.y + slot.y, plane.coord)
        eye + (target - eye) * lambda
    }
}
