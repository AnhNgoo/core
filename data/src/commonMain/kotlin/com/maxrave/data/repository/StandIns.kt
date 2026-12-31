/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Based on Joseo by SrCapuchino (StandIns.kt, da379cf).
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file).
 */

package com.maxrave.data.repository

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.TimeSource

/**
 * Bounded cache of verified substitute videoIds for unavailable YouTube Music tracks.
 *
 * Avoids repeating expensive search lookups on retries and prevents playing the same failing id
 * again while keeping negative lookups cooled down for [missCooldownMs].
 */
internal class StandIns(
    private val maxEntries: Int = 128,
    private val missCooldownMs: Long = 5 * 60 * 1000L,
    private val clockMs: () -> Long = defaultClockMs,
) {
    private sealed interface Entry {
        data class Hit(
            val substituteId: String,
        ) : Entry

        data class Miss(
            val expiresAtMs: Long,
        ) : Entry
    }

    private val mutex = Mutex()
    private val entries = LinkedHashMap<String, Entry>()

    /**
     * Returns a verified substitute videoId different from [videoId], or null if none was found or
     * a recent miss is still cooling down.
     */
    suspend fun resolve(
        videoId: String,
        lookup: suspend () -> String?,
    ): String? {
        val now = clockMs()
        mutex.withLock {
            when (val cached = entries[videoId]) {
                is Entry.Hit -> return cached.substituteId
                is Entry.Miss -> if (now < cached.expiresAtMs) return null
                null -> Unit
            }
        }
        val candidate = lookup()?.takeIf { it.isNotBlank() && it != videoId }
        val expiresAt = clockMs() + missCooldownMs
        mutex.withLock {
            // Re-insert so the map stays ordered from oldest to newest.
            entries.remove(videoId)
            while (entries.size >= maxEntries) {
                val oldestKey = entries.entries.firstOrNull()?.key ?: break
                entries.remove(oldestKey)
            }
            entries[videoId] = if (candidate != null) Entry.Hit(candidate) else Entry.Miss(expiresAt)
        }
        return candidate
    }

    companion object {
        private val epoch = TimeSource.Monotonic.markNow()
        private val defaultClockMs: () -> Long = { epoch.elapsedNow().inWholeMilliseconds }
    }
}
