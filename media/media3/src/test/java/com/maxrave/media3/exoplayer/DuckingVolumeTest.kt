/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file).
 */

package com.maxrave.media3.exoplayer

import org.junit.Assert.assertEquals
import org.junit.Test

/** Covers Android Auto ducking volume persistence across track swaps and crossfades (Muzix 99199f3). */
class DuckingVolumeTest {
    @Test
    fun `returns full volume when not ducked`() {
        assertEquals(0.8f, duckedVolume(0.8f, ducked = false, duckFactor = 0.2f), 0.0001f)
    }

    @Test
    fun `attenuates volume when ducked`() {
        assertEquals(0.16f, duckedVolume(0.8f, ducked = true, duckFactor = 0.2f), 0.0001f)
    }

    @Test
    fun `clamps volume inside unit interval`() {
        assertEquals(1.0f, duckedVolume(1.5f, ducked = false, duckFactor = 0.2f), 0.0001f)
        assertEquals(0.0f, duckedVolume(-0.2f, ducked = true, duckFactor = 0.2f), 0.0001f)
    }
}
