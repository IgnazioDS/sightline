package com.example.sightline.domain

private const val EYE_HEIGHT = 1.65f

/**
 * The pictures in play order. Both are in room coordinates, relative to the start.
 * The bird hangs on the wall straight ahead; the fish hangs on the wall to the right, so the player must turn.
 */
object Levels {
    private val birdPlane = Plane(Axis.Z, -2.2f, Vec3(0f, 1.5f, -2.2f))
    private val fishPlane = Plane(Axis.X, 2.2f, Vec3(2.2f, 1.5f, -0.9f))

    val bird: Level = buildLevel(
        name = "Bird",
        outline = BIRD_OUTLINE,
        plane = birdPlane,
        spot = spotBeside(birdPlane, ROOM_START_EYE, lateral = 0.8f, distance = 2.0f, height = EYE_HEIGHT),
    )

    val fish: Level = buildLevel(
        name = "Fish",
        outline = FISH_OUTLINE,
        plane = fishPlane,
        spot = spotBeside(fishPlane, ROOM_START_EYE, lateral = 0f, distance = 1.7f, height = EYE_HEIGHT),
    )

    val all: List<Level> = listOf(bird, fish)
}
