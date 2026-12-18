package com.example.sightline.domain

/** Gap between a panel and the wall it hangs on, in metres. */
const val PANEL_OFFSET = 0.05f

/** Depth of each piece along its ray from the spot (0 = at the spot, 1 = on the wall). Kept between 0.6 and 0.74. */
private val DEPTH_SPREAD = listOf(0.60f, 0.70f, 0.66f, 0.74f, 0.68f, 0.62f, 0.72f, 0.64f)

/**
 * One picture to find: the wall it hangs on, the single spot where the pieces line up, and the pieces.
 * [normal] is the unit normal of the wall, pointing back toward where the player starts.
 */
data class Level(
    val name: String,
    val plane: Plane,
    val normal: Vec3,
    val spot: Vec3,
    val pieces: List<Triangle>,
) {
    /** Middle of the picture in room coordinates: where the head should face. */
    val wallCentre: Vec3 = slotWorldPosition(plane, Vec2(0f, 0f))

    /** Each piece's slot on the wall, in wall coordinates. */
    val slots: List<Vec2> = pieces.map { it.centroid() }

    val lambdas: List<Float> = pieces.indices.map { DEPTH_SPREAD[it % DEPTH_SPREAD.size] }

    /** Where each piece floats before it settles, in room coordinates. */
    val shardStarts: List<Vec3> = pieces.indices.map { pieceOrigin(spot, plane, pieces[it], lambdas[it]) }

    /** A point just in front of the picture, on the viewer's side, at [height]. Panels sit here. */
    fun panelPosition(height: Float): Vec3 = Vec3(wallCentre.x, height, wallCentre.z) + normal * PANEL_OFFSET
}

fun buildLevel(name: String, outline: List<Vec2>, plane: Plane, spot: Vec3): Level =
    Level(
        name = name,
        plane = plane,
        normal = wallNormalToward(plane, ROOM_START_EYE),
        spot = spot,
        pieces = triangulate(outline),
    )

/** Unit normal of [plane] on the side where [viewer] stands; the wall is axis-aligned. */
fun wallNormalToward(plane: Plane, viewer: Vec3): Vec3 {
    val side = if (viewer.along(plane.axis) >= plane.coord) 1f else -1f
    return when (plane.axis) {
        Axis.Z -> Vec3(0f, 0f, side)
        Axis.X -> Vec3(side, 0f, 0f)
    }
}

/**
 * A spot in front of [plane], seen by someone facing the wall from the side [viewer] stands on.
 * [lateral] is metres to the viewer's right of the wall's middle, [distance] metres out from the wall, at [height].
 */
fun spotBeside(plane: Plane, viewer: Vec3, lateral: Float, distance: Float, height: Float): Vec3 {
    val normal = wallNormalToward(plane, viewer)
    val facing = normal * -1f
    val right = Vec3(-facing.z, 0f, facing.x)
    val wall = slotWorldPosition(plane, Vec2(0f, 0f))
    return Vec3(wall.x, height, wall.z) + right * lateral + normal * distance
}

private fun Vec3.along(axis: Axis): Float = when (axis) {
    Axis.X -> x
    Axis.Z -> z
}
