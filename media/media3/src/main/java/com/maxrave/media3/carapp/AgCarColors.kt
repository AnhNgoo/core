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

/**
 * High-contrast color tokens for Android Auto / head-unit screens (e.g. Mitsubishi Xforce).
 * Keeping car colors in one place keeps day/night readability consistent without scattering literals.
 */
internal object AgCarColors {
    // Crisp teal/cyan accent readable against dark automotive themes; dark variant for light mode.
    val Accent: CarColor = CarColor.createCustom(0xFF0E7490.toInt(), 0xFF38BDF8.toInt())
    val AccentPositive: CarColor = CarColor.createCustom(0xFF15803D.toInt(), 0xFF4ADE80.toInt())
    val Muted: CarColor = CarColor.createCustom(0xFF475569.toInt(), 0xFF94A3B8.toInt())
}
