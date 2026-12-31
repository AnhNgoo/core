/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Based on ShiroiKuma Ongaku Otsu (SkCarColors.kt, f1bd799).
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file).
 */

package com.maxrave.media3.carapp

import androidx.car.app.model.CarColor
import com.maxrave.domain.manager.CarAccentTheme

/**
 * High-contrast color tokens for Android Auto / head-unit screens (e.g. Mitsubishi Xforce).
 * Supports user-selectable accent themes while keeping day/night readability consistent.
 */
internal object AgCarColors {
    val Accent: CarColor = accentFor(CarAccentTheme.CYAN)
    val AccentPositive: CarColor = CarColor.createCustom(0xFF15803D.toInt(), 0xFF4ADE80.toInt())
    val Muted: CarColor = CarColor.createCustom(0xFF475569.toInt(), 0xFF94A3B8.toInt())

    fun accentColors(theme: CarAccentTheme): Pair<Int, Int> =
        when (theme) {
            CarAccentTheme.CYAN -> 0xFF0E7490.toInt() to 0xFF38BDF8.toInt()
            CarAccentTheme.RED -> 0xFFB91C1C.toInt() to 0xFFF87171.toInt()
            CarAccentTheme.AMBER -> 0xFFB45309.toInt() to 0xFFFBBF24.toInt()
            CarAccentTheme.EMERALD -> 0xFF047857.toInt() to 0xFF34D399.toInt()
            CarAccentTheme.VIOLET -> 0xFF6D28D9.toInt() to 0xFFA78BFA.toInt()
        }

    fun accentFor(theme: CarAccentTheme): CarColor {
        val (light, dark) = accentColors(theme)
        return CarColor.createCustom(light, dark)
    }
}
