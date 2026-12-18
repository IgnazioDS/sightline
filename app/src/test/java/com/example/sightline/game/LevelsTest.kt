package com.example.sightline.game

import com.example.sightline.domain.Levels
import com.example.sightline.domain.ROOM_START_EYE
import com.example.sightline.domain.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val EPS = 1e-4f

class LevelsTest {
    private val bird = Levels.bird
    private val fish = Levels.fish

    @Test
    fun birdSpotMatchesTheFirstLevelSolution() {
        assertVec(Vec3(0.8f, 1.65f, -0.2f), bird.spot)
    }

    @Test
    fun fishSpotSitsInFrontOfTheSideWall() {
        assertVec(Vec3(0.5f, 1.65f, -0.9f), fish.spot)
    }

    @Test
    fun wallNormalsPointBackTowardTheStart() {
        assertVec(Vec3(0f, 0f, 1f), bird.normal)
        assertVec(Vec3(-1f, 0f, 0f), fish.normal)
    }

    @Test
    fun levelsHaveTheirPieceCounts() {
        assertEquals(17, bird.pieces.size)
        assertEquals(10, fish.pieces.size)
    }

    @Test
    fun everyShardLinesUpAtItsSpot() {
        for (level in Levels.all) {
            assertTrue(level.name, allAligned(alignedFlags(level, level.spot, seconds = 0f)))
        }
    }

    @Test
    fun theRoomStartDoesNotLineUpAnyLevel() {
        for (level in Levels.all) {
            assertFalse(level.name, allAligned(alignedFlags(level, ROOM_START_EYE, seconds = 0f)))
        }
    }

    private fun assertVec(expected: Vec3, actual: Vec3) {
        assertEquals(expected.x, actual.x, EPS)
        assertEquals(expected.y, actual.y, EPS)
        assertEquals(expected.z, actual.z, EPS)
    }
}
