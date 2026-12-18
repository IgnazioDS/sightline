package com.example.sightline.domain

/**
 * Room position of wall point [wall] seen along the ray from [eye], placed [lambda] of the way from the eye
 * to the wall (0 = at the eye, 1 = on the wall). Scaling about the eye keeps the projection exact.
 */
fun pointOnRay(eye: Vec3, plane: Plane, wall: Vec2, lambda: Float): Vec3 =
    eye + (slotWorldPosition(plane, wall) - eye) * lambda

/** Room positions of a piece's corners, each on its own ray at depth [lambda]. */
fun pieceCorners(eye: Vec3, plane: Plane, piece: Triangle, lambda: Float): List<Vec3> =
    piece.vertices.map { pointOnRay(eye, plane, it, lambda) }

/** Room position of a piece's origin (its centre), placed at depth [lambda] on the ray through that centre. */
fun pieceOrigin(eye: Vec3, plane: Plane, piece: Triangle, lambda: Float): Vec3 =
    pointOnRay(eye, plane, piece.centroid(), lambda)

/** A piece's corners relative to its centre, in the wall plane. The renderer builds the mesh from these. */
fun pieceLocalCorners(piece: Triangle): List<Vec2> {
    val centre = piece.centroid()
    return piece.vertices.map { it - centre }
}
