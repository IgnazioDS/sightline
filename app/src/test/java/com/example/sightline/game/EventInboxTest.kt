package com.example.sightline.game

import org.junit.Assert.assertEquals
import org.junit.Test

class EventInboxTest {
    @Test
    fun drainReturnsEventsInOrderAndEmptiesTheInbox() {
        val inbox = EventInbox()
        inbox.post(GameEvent.Select)
        inbox.post(GameEvent.Restart)
        assertEquals(listOf(GameEvent.Select, GameEvent.Restart), inbox.drain())
        assertEquals(emptyList<GameEvent>(), inbox.drain())
    }

    @Test
    fun cardButtonsSendTheMatchingEvent() {
        assertEquals(GameEvent.Restart, CardButton.RESTART.toEvent())
        assertEquals(GameEvent.Continue, CardButton.NEXT.toEvent())
        assertEquals(GameEvent.Continue, CardButton.PLAY_AGAIN.toEvent())
    }
}
