/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Based on NnhacNheo by baotrq (baotrq/core 9ad0431).
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file).
 */

package org.simpmusic.lyrics.parser

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.simpmusic.lyrics.domain.Lyrics

@Serializable
private data class YouLyPlusResponse(
    val type: String? = null,
    val lyrics: List<YouLyPlusLine>? = null,
)

@Serializable
private data class YouLyPlusLine(
    val time: Long = 0L,
    val duration: Long = 0L,
    val text: String = "",
    val syllabus: List<YouLyPlusWord>? = null,
)

@Serializable
private data class YouLyPlusWord(
    val time: Long = 0L,
    val duration: Long = 0L,
    val text: String = "",
)

private val youLyPlusJson =
    Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

/**
 * Parses a YouLyPlus / LyricsPlus v2 JSON response into [Lyrics].
 * Returns null when the response has no usable non-blank lines.
 */
fun parseYouLyPlusLyrics(
    jsonText: String,
    id: String? = null,
): Lyrics? {
    val parsed = runCatching { youLyPlusJson.decodeFromString<YouLyPlusResponse>(jsonText) }.getOrNull() ?: return null
    val rawLines = parsed.lyrics.orEmpty()
    if (rawLines.isEmpty()) return null
    val lines =
        rawLines.mapNotNull { line ->
            val words = line.text.trim()
            if (words.isEmpty()) return@mapNotNull null
            val startMs = line.time.coerceAtLeast(0L)
            val endMs = if (line.duration > 0L) startMs + line.duration else startMs
            Lyrics.LyricsX.Line(
                startTimeMs = startMs.toString(),
                endTimeMs = endMs.toString(),
                syllables = line.syllabus?.mapNotNull { it.text.takeIf(String::isNotBlank) }?.takeIf { it.isNotEmpty() },
                words = words,
            )
        }
    if (lines.isEmpty()) return null
    val isWordSynced = parsed.type.equals("Word", ignoreCase = true) || lines.any { !it.syllables.isNullOrEmpty() }
    return Lyrics(
        lyrics =
            Lyrics.LyricsX(
                lines = lines,
                syncType = if (isWordSynced) "RICH_SYNCED" else "LINE_SYNCED",
            ),
        id = id,
    )
}
