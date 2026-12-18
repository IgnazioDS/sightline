package com.example.sightline.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class PieceGeometryTest {
    private val plane = Levels.bird.plane
    private val eye = Levels.bird.spot

    @Test
    fun everyCornerProjectsOntoItsWallPositionFromTheSolution() {
        Levels.bird.pieces.forEachIndexed { index, piece ->
            val corners = pieceCorners(eye, plane, piece, Levels.bird.lambdas[index])
            corners.zip(piece.vertices).forEach { (corner, wall) ->
                val apparent = apparentOnWall(eye, corner, plane)!!
                assertEquals(wall.x, apparent.x, 1e-4f)
                assertEquals(wall.y, apparent.y, 1e-4f)
            }
        }
    }

    @Test
    fun everyPieceIsAlignedFromTheSolutionEye() {
        Levels.bird.pieces.forEachIndexed { index, _ ->
            val error = alignmentError(eye, Levels.bird.shardStarts[index], plane, Levels.bird.slots[index])!!
            assertTrue("piece $index error $error", error < 1e-4f)
        }
    }

    @Test
    fun projectedPiecesTileTheOutlineFromTheSolution() {
        val projectedArea = Levels.bird.pieces.indices.sumOf { index ->
            val corners = pieceCorners(eye, plane, Levels.bird.pieces[index], Levels.bird.lambdas[index])
            val wall = corners.map { apparentOnWall(eye, it, plane)!! }
            signedArea(wall).toDouble()
        }
        assertEquals(signedArea(BIRD_OUTLINE).toDouble(), projectedArea, 1e-4)
    }

    @Test
    fun everyPieceIsMisalignedFromTheStartPosition() {
        val misaligned = Levels.bird.pieces.indices.count { index ->
            !isAligned(alignmentError(ROOM_START_EYE, Levels.bird.shardStarts[index], plane, Levels.bird.slots[index]))
        }
        assertEquals(Levels.bird.pieces.size, misaligned)
    }

    @Test
    fun localCornersAreCentredOnThePiece() {
        Levels.bird.pieces.forEach { piece ->
            val local = pieceLocalCorners(piece)
            assertEquals(0f, local.sumOf { it.x.toDouble() }.toFloat(), 1e-5f)
            assertEquals(0f, local.sumOf { it.y.toDouble() }.toFloat(), 1e-5f)
        }
    }

    @Test
    fun scaledMeshCornersLandOnTheRayCorners() {
        // The renderer places each piece at its origin and scales its local corners by lambda.
        // That must give the same room positions as placing each corner on its ray directly.
        Levels.bird.pieces.forEachIndexed { index, piece ->
            val lambda = Levels.bird.lambdas[index]
            val origin = pieceOrigin(eye, plane, piece, lambda)
            val local = pieceLocalCorners(piece)
            val corners = pieceCorners(eye, plane, piece, lambda)
            local.zip(corners).forEach { (offset, expected) ->
                assertEquals(expected.x, origin.x + lambda * offset.x, 1e-4f)
                assertEquals(expected.y, origin.y + lambda * offset.y, 1e-4f)
                assertEquals(expected.z, origin.z, 1e-4f)
            }
        }
    }

    @Test
    fun pointOnRayStaysOnTheEyeSideOfTheWallForLambdaBelowOne() {
        val wall = Vec2(0.1f, 0.2f)
        val point = pointOnRay(eye, plane, wall, 0.6f)
        assertTrue(abs(point.z - eye.z) < abs(plane.coord - eye.z))
    }
}
