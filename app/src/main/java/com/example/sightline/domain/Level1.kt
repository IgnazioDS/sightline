package com.example.sightline.domain

/** Level 1 layout, in metres, room frame: floor origin, +Y up, forward is -Z. */
object Level1 {
    val plane = Plane(Axis.Z, -2.2f, Vec3(0f, 1.5f, -2.2f))

    /** The solution: where the player must stand, at a typical standing head height. */
    val eye = Vec3(0.8f, 1.65f, -0.2f)

    /** Where the head starts, as measured in the spike (about 1.65 m). */
    val startEye = Vec3(0f, 1.65f, 0f)

    /**
     * Depth of each piece along its ray from [eye] (0 = at the eye, 1 = on the wall).
     * Kept between 0.6 and 0.74 so that a head 10 cm off the solution moves the picture
     * by only a few centimetres, which keeps the alignment threshold forgiving.
     */
    private val depthSpread = listOf(0.60f, 0.70f, 0.66f, 0.74f, 0.68f, 0.62f, 0.72f, 0.64f)

    /** The picture cut into flat pieces, in wall coordinates. */
    val pieces: List<Triangle> = triangulate(BIRD_OUTLINE)

    /** Each piece's slot: its centre on the wall, in wall coordinates. */
    val slots: List<Vec2> = pieces.map { it.centroid() }

    val lambdas: List<Float> = pieces.indices.map { depthSpread[it % depthSpread.size] }

    /** Where each piece floats before it settles, in room coordinates. */
    val shardStarts: List<Vec3> = pieces.indices.map { pieceOrigin(eye, plane, pieces[it], lambdas[it]) }
}
