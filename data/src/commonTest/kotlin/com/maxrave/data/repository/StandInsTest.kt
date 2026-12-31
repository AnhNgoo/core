/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Based on Joseo by SrCapuchino (StandInsTest.kt, da379cf).
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file).
 */

package com.maxrave.data.repository

import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private fun runSuspend(block: suspend () -> Unit) {
    var failure: Throwable? = null
    block.startCoroutine(Continuation(EmptyCoroutineContext) { failure = it.exceptionOrNull() })
    failure?.let { throw it }
}

class StandInsTest {
    @Test
    fun `caches substitute and skips repeated lookups`() =
        runSuspend {
            var now = 0L
            var calls = 0
            val standIns = StandIns(maxEntries = 4, missCooldownMs = 1_000L, clockMs = { now })

            val first = standIns.resolve("bad") { calls++; "alt" }
            val second = standIns.resolve("bad") { calls++; "other" }

            assertEquals("alt", first)
            assertEquals("alt", second)
            assertEquals(1, calls)
        }

    @Test
    fun `rejects original videoId as its own substitute`() =
        runSuspend {
            val standIns = StandIns(clockMs = { 0L })
            assertNull(standIns.resolve("same") { "same" })
            assertNull(standIns.resolve("blank") { "  " })
        }

    @Test
    fun `miss cools down until cooldown expires`() =
        runSuspend {
            var now = 100L
            var calls = 0
            val standIns = StandIns(missCooldownMs = 500L, clockMs = { now })

            assertNull(standIns.resolve("missing") { calls++; null })
            now = 599L
            assertNull(standIns.resolve("missing") { calls++; "later" })
            assertEquals(1, calls)

            now = 600L
            assertEquals("later", standIns.resolve("missing") { calls++; "later" })
            assertEquals(2, calls)
        }

    @Test
    fun `evicts oldest entry when exceeding maxEntries`() =
        runSuspend {
            var calls = 0
            val standIns = StandIns(maxEntries = 2, clockMs = { 0L })

            assertEquals("a1", standIns.resolve("a") { calls++; "a1" })
            assertEquals("b1", standIns.resolve("b") { calls++; "b1" })
            assertEquals("c1", standIns.resolve("c") { calls++; "c1" })
            assertEquals("a2", standIns.resolve("a") { calls++; "a2" })
            assertEquals(4, calls)
        }
}
