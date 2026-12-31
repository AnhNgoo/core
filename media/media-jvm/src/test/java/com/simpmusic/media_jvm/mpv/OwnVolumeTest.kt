/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Based on Joseo by SrCapuchino (OwnVolume.kt, 3b2f163).
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file).
 */

package com.simpmusic.media_jvm.mpv

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OwnVolumeTest {
    @Test
    fun `shared mixer mode splits master into ao-volume and fade into software volume`() {
        val (ao, soft) = mpvVolumeTargets(masterPercent = 80, fadePercent = 50, sleepPercent = 50, ownVolume = false)
        assertEquals(40.0, ao ?: -1.0, 0.0001)
        assertEquals(50.0, soft, 0.0001)
    }

    @Test
    fun `own volume mode leaves ao-volume null and combines gain in software volume`() {
        val (ao, soft) = mpvVolumeTargets(masterPercent = 80, fadePercent = 50, sleepPercent = 50, ownVolume = true)
        assertNull(ao)
        assertEquals(20.0, soft, 0.0001)
    }

    @Test
    fun `clamps percentages inside 0 to 100`() {
        val (ao, soft) = mpvVolumeTargets(masterPercent = 150, fadePercent = -10, sleepPercent = 120, ownVolume = true)
        assertNull(ao)
        assertEquals(0.0, soft, 0.0001)
    }
}
