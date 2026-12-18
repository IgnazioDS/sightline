package com.example.sightline.domain

private const val EAR_EPSILON = 1e-7f

/** A flat triangle in wall coordinates, corners counter-clockwise as seen from the viewer. */
data class Triangle(val a: Vec2, val b: Vec2, val c: Vec2) {
    val vertices: List<Vec2> get() = listOf(a, b, c)

    fun centroid(): Vec2 = Vec2((a.x + b.x + c.x) / 3f, (a.y + b.y + c.y) / 3f)
}

/** Area enclosed by [polygon]. Positive when its corners run counter-clockwise. */
fun signedArea(polygon: List<Vec2>): Float {
    val twiceArea = polygon.indices.fold(0f) { sum, i ->
        val p = polygon[i]
        val q = polygon[(i + 1) % polygon.size]
        sum + (p.x * q.y - q.x * p.y)
    }
    return twiceArea / 2f
}

/**
 * Cuts a simple polygon into triangles by ear clipping. The triangles tile the outline exactly,
 * so neighbouring pieces meet edge to edge. Accepts either winding; returns counter-clockwise triangles.
 */
fun triangulate(outline: List<Vec2>): List<Triangle> {
    require(outline.size >= 3) { "An outline needs at least three corners" }
    val ring = if (signedArea(outline) >= 0f) outline else outline.asReversed()
    return clipEars(ring, emptyList())
}

private tailrec fun clipEars(ring: List<Vec2>, done: List<Triangle>): List<Triangle> {
    if (ring.size == 3) return done + Triangle(ring[0], ring[1], ring[2])
    val ear = earIndex(ring) ?: throw IllegalArgumentException("Outline is not a simple polygon")
    val n = ring.size
    val triangle = Triangle(ring[(ear + n - 1) % n], ring[ear], ring[(ear + 1) % n])
    return clipEars(ring.filterIndexed { index, _ -> index != ear }, done + triangle)
}

/** Index of a convex corner whose triangle holds no other corner, or null if the outline is not simple. */
private fun earIndex(ring: List<Vec2>): Int? {
    val n = ring.size
    return (0 until n).firstOrNull { i ->
        val prev = (i + n - 1) % n
        val next = (i + 1) % n
        orientation(ring[prev], ring[i], ring[next]) > EAR_EPSILON &&
            ring.indices.none { j ->
                j != prev && j != i && j != next && insideOrOn(ring[j], ring[prev], ring[i], ring[next])
            }
    }
}

/** Positive when a -> b -> c turns left (counter-clockwise). */
private fun orientation(a: Vec2, b: Vec2, c: Vec2): Float =
    (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x)

/** True when [p] is inside the counter-clockwise triangle a, b, c, or on its edge. */
private fun insideOrOn(p: Vec2, a: Vec2, b: Vec2, c: Vec2): Boolean =
    orientation(a, b, p) >= -EAR_EPSILON &&
        orientation(b, c, p) >= -EAR_EPSILON &&
        orientation(c, a, p) >= -EAR_EPSILON
