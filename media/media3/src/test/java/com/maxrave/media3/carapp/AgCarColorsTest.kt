/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Based on ShiroiKuma Ongaku Otsu (SkCarColors.kt, f1bd799).
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file).
 */

package com.maxrave.media3.carapp

import com.maxrave.domain.manager.CarAccentTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class AgCarColorsTest {
    @Test
    fun `parses valid theme keys case-insensitively and falls back to cyan`() {
        assertEquals(CarAccentTheme.CYAN, CarAccentTheme.fromKey(null))
        assertEquals(CarAccentTheme.CYAN, CarAccentTheme.fromKey("unknown"))
        assertEquals(CarAccentTheme.RED, CarAccentTheme.fromKey("RED"))
        assertEquals(CarAccentTheme.AMBER, CarAccentTheme.fromKey(" amber "))
        assertEquals(CarAccentTheme.EMERALD, CarAccentTheme.fromKey("emerald"))
        assertEquals(CarAccentTheme.VIOLET, CarAccentTheme.fromKey("violet"))
    }

    @Test
    fun `every car theme provides distinct light and dark high-contrast colors`() {
        val pairs = CarAccentTheme.entries.map { AgCarColors.accentColors(it) }
        assertEquals(CarAccentTheme.entries.size, pairs.toSet().size)
        pairs.forEach { (light, dark) ->
            assertNotEquals(light, dark)
        }
    }
}
