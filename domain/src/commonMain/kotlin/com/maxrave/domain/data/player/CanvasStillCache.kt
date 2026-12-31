/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Based on Muzix by jpcmpc123 (9140663 / 1a48536).
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file).
 */

package com.maxrave.domain.data.player

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Bounded LRU RAM cache of Frame-1 Canvas/animated artwork URLs so swiping back and forth
 * between tracks shows artwork instantaneously without flashing blank.
 */
class CanvasStillCache(
    private val maxEntries: Int = 32,
) {
    private val mutex = Mutex()
    private val entries = LinkedHashMap<String, String>()

    suspend fun get(videoId: String): String? =
        mutex.withLock {
            val value = entries.remove(videoId) ?: return@withLock null
            entries[videoId] = value
            value
        }

    suspend fun put(
        videoId: String,
        url: String,
    ) {
        if (videoId.isBlank() || url.isBlank()) return
        mutex.withLock {
            entries.remove(videoId)
            while (entries.size >= maxEntries) {
                val oldest = entries.entries.firstOrNull()?.key ?: break
                entries.remove(oldest)
            }
            entries[videoId] = url
        }
    }

    suspend fun size(): Int = mutex.withLock { entries.size }
}
