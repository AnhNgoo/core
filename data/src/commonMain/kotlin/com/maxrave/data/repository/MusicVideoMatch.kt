/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Based on Nhac Nheo by baotrq (baotrq/core 53ad6d7 / a0a3605).
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file).
 */

package com.maxrave.data.repository

import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.utils.trackMatchScore
import kotlin.math.abs

private const val MV_DURATION_TOLERANCE_SECONDS = 5
private val REJECTED_MV_TERMS =
    listOf("lyric video", "lyrics video", "official audio", "audio only", "karaoke", "instrumental", "cover", "nightcore", "8d audio", "sped up", "slowed")

/**
 * Selects the best matching official music video for a song [title]/[artists]/[durationSeconds],
 * rejecting lyric videos, audio-only uploads, karaoke, covers, and mismatched durations (> 5s).
 */
fun pickMatchingMusicVideo(
    title: String,
    artists: List<String>,
    durationSeconds: Int,
    candidates: List<Track>,
): Track? =
    candidates
        .filter { candidate ->
            if (!candidate.isAvailable) return@filter false
            val lower = candidate.title.lowercase()
            if (REJECTED_MV_TERMS.any { it in lower }) return@filter false
            val candidateSeconds = candidate.durationSeconds ?: 0
            durationSeconds <= 0 || candidateSeconds <= 0 || abs(candidateSeconds - durationSeconds) <= MV_DURATION_TOLERANCE_SECONDS
        }.mapNotNull { candidate ->
            val score = trackMatchScore(title, artists, candidate.title, candidate.artists.orEmpty().map { it.name })
            if (score <= 0f) return@mapNotNull null
            val officialBoost = if ("official" in candidate.title.lowercase() && "video" in candidate.title.lowercase()) 0.5f else 0f
            candidate to (score + officialBoost)
        }
        .maxByOrNull { (_, score) -> score }
        ?.first
