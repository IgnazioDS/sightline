package com.example.sightline.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PolygonTest {
    private val square = listOf(Vec2(0f, 0f), Vec2(1f, 0f), Vec2(1f, 1f), Vec2(0f, 1f))

    @Test
    fun squareSplitsIntoTwoTriangles() {
        assertEquals(2, triangulate(square).size)
    }

    @Test
    fun signedAreaIsPositiveForCounterClockwiseOutlines() {
        assertEquals(1f, signedArea(square), 1e-6f)
        assertEquals(-1f, signedArea(square.reversed()), 1e-6f)
    }

    @Test
    fun clockwiseInputIsAcceptedAndGivesCounterClockwisePieces() {
        val pieces = triangulate(square.reversed())
        assertEquals(2, pieces.size)
        pieces.forEach { assertTrue(signedArea(it.vertices) > 0f) }
    }

    @Test
    fun pieceAreasAddUpToTheOutlineArea() {
        val outline = BIRD_OUTLINE
        val pieceArea = triangulate(outline).sumOf { signedArea(it.vertices).toDouble() }
        assertEquals(signedArea(outline).toDouble(), pieceArea, 1e-4)
    }

    @Test
    fun concaveBirdOutlineGivesVerticesMinusTwoPieces() {
        assertEquals(BIRD_OUTLINE.size - 2, triangulate(BIRD_OUTLINE).size)
    }

    @Test
    fun everyPieceIsCounterClockwise() {
        triangulate(BIRD_OUTLINE).forEach { assertTrue(signedArea(it.vertices) > 0f) }
    }

    @Test(expected = IllegalArgumentException::class)
    fun fewerThanThreeCornersIsRejected() {
        triangulate(listOf(Vec2(0f, 0f), Vec2(1f, 0f)))
    }

    @Test
    fun centroidIsTheAverageOfTheCorners() {
        val triangle = Triangle(Vec2(0f, 0f), Vec2(3f, 0f), Vec2(0f, 3f))
        assertEquals(Vec2(1f, 1f), triangle.centroid())
    }
}
