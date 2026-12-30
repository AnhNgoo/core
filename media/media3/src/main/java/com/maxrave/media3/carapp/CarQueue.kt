package com.maxrave.media3.carapp

/** Shared bounds and stable row selection for templated and legacy car hosts. */
internal object CarQueue {
    const val ROOT = "queue"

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
}
