package com.example.sightline.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BoundedRingTest {
    @Test
    fun holdsItemsUpToTheLimitWithoutEviction() {
        val ring = BoundedRing<Int>(3)
        assertEquals(emptyList<Int>(), ring.add(1))
        assertEquals(emptyList<Int>(), ring.add(2))
        assertEquals(emptyList<Int>(), ring.add(3))
        assertEquals(listOf(1, 2, 3), ring.items())
    }

    @Test
    fun evictsTheOldestItemWhenFull() {
        val ring = BoundedRing<Int>(2)
        ring.add(1)
        ring.add(2)
        assertEquals(listOf(1), ring.add(3))
        assertEquals(listOf(2, 3), ring.items())
    }

    @Test
    fun stayingBoundedAcrossManyAdds() {
        val ring = BoundedRing<Int>(4)
        val evicted = (1..100).flatMap { ring.add(it) }
        assertEquals(4, ring.items().size)
        assertEquals((1..96).toList(), evicted)
        assertEquals(listOf(97, 98, 99, 100), ring.items())
    }

    @Test
    fun clearReturnsEverythingHeldAndEmpties() {
        val ring = BoundedRing<String>(3)
        ring.add("a")
        ring.add("b")
        assertEquals(listOf("a", "b"), ring.clear())
        assertTrue(ring.items().isEmpty())
    }

    @Test
    fun rejectsNonPositiveCapacity() {
        val rejected = runCatching { BoundedRing<Int>(0) }.isFailure
        assertTrue(rejected)
    }
}
