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
}
