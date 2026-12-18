package com.example.sightline.audio

/**
 * Holds at most [capacity] items in arrival order. Adding past capacity evicts and returns the
 * oldest items so the caller can release them. Owns its items: callers must release what is returned.
 */
class BoundedRing<T>(private val capacity: Int) {
    init {
        require(capacity > 0) { "capacity must be positive, was $capacity" }
    }

    private val held = ArrayDeque<T>()

    fun add(item: T): List<T> {
        held.addLast(item)
        val evicted = mutableListOf<T>()
        while (held.size > capacity) {
            evicted.add(held.removeFirst())
        }
        return evicted
    }

    fun items(): List<T> = held.toList()

    fun clear(): List<T> {
        val all = held.toList()
        held.clear()
        return all
    }
}
