package com.maxrave.media3.carapp

/** Shared bounds and stable row selection for templated and legacy car hosts. */
internal object CarQueue {
    const val ROOT = "queue"
    const val SUGGESTED = "suggested_queue"

    /**
     * Window covering previously played tracks before [currentIndex] as well as upcoming tracks.
     * Kept separate from [window] so callers needing upcoming-only keep deterministic paging.
     */
    fun windowWithHistory(size: Int, currentIndex: Int, limit: Int, page: Int = 0, historyLead: Int = 3): IntRange {
        if (size <= 0) return IntRange.EMPTY
        val budget = limit.coerceAtLeast(1)
        val anchor =
            if (currentIndex in 0 until size) {
                (currentIndex - historyLead.coerceIn(0, budget / 2)).coerceAtLeast(0)
            } else {
                0
            }
        val offset = anchor + page.toLong() * budget
        return if (offset < 0L) {
            0 until minOf(size.toLong(), offset + budget).toInt().coerceAtLeast(0)
        } else {
            val clamped = offset.coerceAtMost((size - 1).toLong())
            clamped.toInt() until minOf(size.toLong(), clamped + budget).toInt()
        }
    }

    fun window(size: Int, currentIndex: Int, limit: Int, page: Int = 0): IntRange {
        if (size <= 0) return IntRange.EMPTY
        val start = currentIndex.takeIf { it in 0 until size } ?: 0
        val budget = limit.coerceAtLeast(1)
        val lastPage = (size - start - 1) / budget
        val offset = start + page.coerceIn(0, lastPage).toLong() * budget
        return offset.toInt() until minOf(size.toLong(), offset + budget).toInt()
    }

    fun page(size: Int, page: Int, pageSize: Int): IntRange {
        if (size <= 0 || page < 0 || pageSize <= 0) return IntRange.EMPTY
        val start = page.toLong() * pageSize
        if (start >= size) return IntRange.EMPTY
        return start.toInt() until minOf(size.toLong(), start + pageSize).toInt()
    }

    fun resolveRow(rowIds: List<Long>, mediaId: String): Int? {
        if (!mediaId.startsWith("$ROOT/")) return null
        val rowId = mediaId.removePrefix("$ROOT/").toLongOrNull()?.takeIf { it != 0L } ?: return null
        return rowIds.indexOf(rowId).takeIf { it >= 0 }
    }

    /**
     * Decide whether the car queue screen should jump back to page 0 after a queue emission.
     * Appending endless-radio tracks at the tail must NOT reset the page the driver is browsing.
     */
    fun shouldResetPage(previousTrackIds: List<String>, nextTrackIds: List<String>): Boolean {
        if (previousTrackIds.isEmpty() || nextTrackIds.isEmpty()) return previousTrackIds != nextTrackIds
        if (nextTrackIds.size < previousTrackIds.size) return true
        return nextTrackIds.take(previousTrackIds.size) != previousTrackIds
    }
}
