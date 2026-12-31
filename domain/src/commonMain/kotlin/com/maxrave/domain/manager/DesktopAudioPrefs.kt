/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Based on Joseo by SrCapuchino (OwnVolume.kt, 3b2f163).
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file).
 */

package com.maxrave.domain.manager

/** Desktop/Windows audio preferences, read through DataStoreManager.getString/putString. */
object DesktopAudioPrefs {
    /** When TRUE, Desktop mpv scales software volume instead of changing the OS Volume Mixer (ao-volume). */
    const val OWN_VOLUME = "desktop_own_volume"
}
