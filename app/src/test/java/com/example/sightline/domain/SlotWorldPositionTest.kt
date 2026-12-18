package com.example.sightline.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class SlotWorldPositionTest {
    private val eye = Vec3(-1.5f, 1.6f, 0.3f)

    @Test
    fun zWallRoundTripsThroughTheProjection() {
        val plane = Plane(Axis.Z, -2.2f, Vec3(0f, 1.5f, -2.2f))
        val slot = Vec2(0.3f, -0.2f)
        assertRoundTrip(plane, slot)
    }

    @Test
    fun xWallRoundTripsThroughTheProjection() {
        val plane = Plane(Axis.X, 1.8f, Vec3(1.8f, 1.5f, 0.4f))
        val slot = Vec2(0.25f, -0.15f)
        assertRoundTrip(plane, slot)
    }

    @Test
    fun xWallSlotSitsOnTheWallPlane() {
        val plane = Plane(Axis.X, 1.8f, Vec3(1.8f, 1.5f, 0.4f))
        val point = slotWorldPosition(plane, Vec2(0.25f, -0.15f))
        assertEquals(1.8f, point.x, 1e-6f)
    }

    private fun assertRoundTrip(plane: Plane, slot: Vec2) {
        val wallPoint = slotWorldPosition(plane, slot)
        val apparent = apparentOnWall(eye, wallPoint, plane)!!
        assertEquals(slot.x, apparent.x, 1e-5f)
        assertEquals(slot.y, apparent.y, 1e-5f)
    }
}
