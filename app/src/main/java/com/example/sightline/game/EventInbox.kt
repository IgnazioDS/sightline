package com.example.sightline.game

import java.util.concurrent.ConcurrentLinkedQueue

/**
 * Events posted from UI and gesture callbacks. The frame loop drains it once per frame and applies the events
 * in order, so the game state is only ever changed from one place.
 */
class EventInbox {
    private val queue = ConcurrentLinkedQueue<GameEvent>()

    fun post(event: GameEvent) {
        queue.add(event)
    }

    /** Removes and returns every queued event, oldest first. */
    fun drain(): List<GameEvent> = generateSequence { queue.poll() }.toList()
}
