package com.example.sightline.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class PieceGeometryTest {
    private val plane = Level1.plane
    private val eye = Level1.eye

    @Test
    fun everyCornerProjectsOntoItsWallPositionFromTheSolution() {
        Level1.pieces.forEachIndexed { index, piece ->
            val corners = pieceCorners(eye, plane, piece, Level1.lambdas[index])
            corners.zip(piece.vertices).forEach { (corner, wall) ->
                val apparent = apparentOnWall(eye, corner, plane)!!
                assertEquals(wall.x, apparent.x, 1e-4f)
                assertEquals(wall.y, apparent.y, 1e-4f)
            }
        }
    }

    @Test
    fun everyPieceIsAlignedFromTheSolutionEye() {
        Level1.pieces.forEachIndexed { index, _ ->
            val error = alignmentError(eye, Level1.shardStarts[index], plane, Level1.slots[index])!!
            assertTrue("piece $index error $error", error < 1e-4f)
        }
    }

    @Test
    fun projectedPiecesTileTheOutlineFromTheSolution() {
        val projectedArea = Level1.pieces.indices.sumOf { index ->
            val corners = pieceCorners(eye, plane, Level1.pieces[index], Level1.lambdas[index])
            val wall = corners.map { apparentOnWall(eye, it, plane)!! }
            signedArea(wall).toDouble()
        }
        assertEquals(signedArea(BIRD_OUTLINE).toDouble(), projectedArea, 1e-4)
    }

    @Test
    fun everyPieceIsMisalignedFromTheStartPosition() {
        val misaligned = Level1.pieces.indices.count { index ->
            !isAligned(alignmentError(Level1.startEye, Level1.shardStarts[index], plane, Level1.slots[index]))
        }
        assertEquals(Level1.pieces.size, misaligned)
    }

    @Test
    fun localCornersAreCentredOnThePiece() {
        Level1.pieces.forEach { piece ->
            val local = pieceLocalCorners(piece)
            assertEquals(0f, local.sumOf { it.x.toDouble() }.toFloat(), 1e-5f)
            assertEquals(0f, local.sumOf { it.y.toDouble() }.toFloat(), 1e-5f)
        }
    }

    @Test
    fun scaledMeshCornersLandOnTheRayCorners() {
        // The renderer places each piece at its origin and scales its local corners by lambda.
        // That must give the same room positions as placing each corner on its ray directly.
        Level1.pieces.forEachIndexed { index, piece ->
            val lambda = Level1.lambdas[index]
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
