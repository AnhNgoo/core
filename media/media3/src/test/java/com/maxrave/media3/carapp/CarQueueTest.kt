package com.maxrave.media3.carapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CarQueueTest {
    @Test
    fun `window starts at current row and respects host budget`() {
        assertEquals(6 until 9, CarQueue.window(12, 6, 3))
        assertEquals(9 until 12, CarQueue.window(12, 6, 3, 1))
        assertEquals(9 until 12, CarQueue.window(12, 6, 3, Int.MAX_VALUE))
    }

    @Test
    fun `empty and invalid host budgets never create invalid sublists`() {
        assertEquals(IntRange.EMPTY, CarQueue.window(0, -1, 0))
        assertEquals(0 until 1, CarQueue.window(4, -1, 0))
        assertEquals(0 until 4, CarQueue.window(4, 20, Int.MAX_VALUE))
    }

    @Test
    fun `stale selected row does not play replacement at same index`() {
        assertEquals(1, CarQueue.resolveRow(listOf(11L, 12L, 13L), "queue/12"))
        assertEquals(0, CarQueue.resolveRow(listOf(12L, 13L), "queue/12"))
        assertNull(CarQueue.resolveRow(listOf(11L, 13L), "queue/12"))
    }

    @Test
    fun `malformed and non queue requests cannot select rows`() {
        listOf("song/12", "queue/0", "queue/nope", "queue/12/13").forEach {
            assertNull(CarQueue.resolveRow(listOf(0L, 12L), it))
        }
    }

    @Test
    fun `browse pagination cannot overflow or repeat first page`() {
        assertEquals(2 until 4, CarQueue.page(5, 1, 2))
        assertEquals(4 until 5, CarQueue.page(5, 2, 2))
        assertEquals(IntRange.EMPTY, CarQueue.page(5, Int.MAX_VALUE, Int.MAX_VALUE))
        assertEquals(IntRange.EMPTY, CarQueue.page(5, -1, 2))
        assertEquals(IntRange.EMPTY, CarQueue.page(5, 0, 0))
    }

    @Test
    fun `history window includes recently played tracks before current row`() {
        // Queue of 12 tracks, playing index 6, host budget 8, historyLead 3 -> starts at 3 (3,4,5 played, 6 current, 7..10 next).
        assertEquals(3 until 11, CarQueue.windowWithHistory(12, 6, 8, page = 0, historyLead = 3))
        // Paging backwards from page 0 shows earlier played tracks.
        assertEquals(0 until 3, CarQueue.windowWithHistory(12, 6, 8, page = -1, historyLead = 3))
        // Small host budget clamps historyLead to budget/2 so current track stays visible.
        assertEquals(4 until 8, CarQueue.windowWithHistory(12, 6, 4, page = 0, historyLead = 3))
        // Empty queue stays empty.
        assertEquals(IntRange.EMPTY, CarQueue.windowWithHistory(0, -1, 6))
    }

    @Test
    fun `appending radio tracks does not reset queue page`() {
        val before = listOf("a", "b", "c", "d")
        val appended = listOf("a", "b", "c", "d", "e", "f")
        assertEquals(false, CarQueue.shouldResetPage(before, appended))
        assertEquals(true, CarQueue.shouldResetPage(before, listOf("x", "b", "c", "d")))
        assertEquals(true, CarQueue.shouldResetPage(before, listOf("a", "b")))
        assertEquals(true, CarQueue.shouldResetPage(emptyList(), before))
        assertEquals(false, CarQueue.shouldResetPage(emptyList(), emptyList()))
    }

    @Test
    fun `voice query strips compound vietnamese and english command prefixes`() {
        val clean = com.maxrave.media3.service.callback.SimpleMediaSessionCallback.Companion::cleanVoiceQuery
        assertEquals("Có Sao Cũng Đành", clean("tìm kiếm và bật bài Có Sao Cũng Đành"))
        assertEquals("Có Sao Cũng Đành", clean("Tìm và phát bài hát Có Sao Cũng Đành"))
        assertEquals("Có Sao Cũng Đành", clean("Bật bài Có Sao Cũng Đành"))
        assertEquals("Có Sao Cũng Đành", clean("tìm kiếm và mở bài Có Sao Cũng Đành"))
        assertEquals("Hotel California", clean("search and play song Hotel California"))
        assertEquals("Có Sao Cũng Đành", clean("Có Sao Cũng Đành"))
    }
}
