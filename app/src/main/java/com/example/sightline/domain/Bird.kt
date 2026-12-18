package com.example.sightline.domain

/** Half-size of the dark backdrop behind the picture, in metres. The picture must fit inside it. */
const val BACKDROP_HALF_WIDTH = 0.6f
const val BACKDROP_HALF_HEIGHT = 0.45f

/**
 * Side view of a bird in flight, facing right, one wing raised, forked tail.
 * Wall coordinates (u right, v up), centred on the wall's middle. Original shape, made in code.
 */
val BIRD_OUTLINE: List<Vec2> = listOf(
    Vec2(0.46f, -0.13f), Vec2(0.32f, -0.07f), Vec2(0.26f, 0.03f), Vec2(0.14f, 0.01f),
    Vec2(0.06f, -0.03f), Vec2(-0.10f, 0.09f), Vec2(-0.36f, 0.27f), Vec2(-0.26f, 0.13f),
    Vec2(-0.14f, 0.01f), Vec2(-0.12f, -0.09f), Vec2(-0.30f, -0.13f), Vec2(-0.46f, -0.17f),
    Vec2(-0.36f, -0.20f), Vec2(-0.42f, -0.27f), Vec2(-0.16f, -0.25f), Vec2(0.02f, -0.27f),
    Vec2(0.18f, -0.25f), Vec2(0.30f, -0.21f), Vec2(0.34f, -0.17f),
)
