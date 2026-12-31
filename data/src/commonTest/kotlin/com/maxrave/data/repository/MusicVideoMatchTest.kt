/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Based on Nhac Nheo by baotrq (baotrq/core 53ad6d7).
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file).
 */

package com.maxrave.data.repository

import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.searchResult.songs.Artist
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MusicVideoMatchTest {
    @Test
    fun `prefers official music video and rejects lyric or audio-only uploads`() {
        val lyric = track("l1", "Starboy (Official Lyric Video)", 230, "The Weeknd")
        val audio = track("a1", "Starboy (Official Audio)", 230, "The Weeknd")
        val official = track("v1", "Starboy (Official Music Video)", 231, "The Weeknd")
        assertEquals(official, pickMatchingMusicVideo("Starboy", listOf("The Weeknd"), 230, listOf(lyric, audio, official)))
    }

    @Test
    fun `rejects candidate outside 5-second duration tolerance`() {
        val longCut = track("v2", "Starboy (Official Video)", 250, "The Weeknd")
        assertNull(pickMatchingMusicVideo("Starboy", listOf("The Weeknd"), 230, listOf(longCut)))
    }

    @Test
    fun `official label cannot rescue a different recording`() {
        val unrelated = track("v3", "Different (Official Video)", 230, "Other artist")
        assertNull(pickMatchingMusicVideo("Example song", listOf("Example artist"), 230, listOf(unrelated)))
    }

    @Test
    fun `canonicalizes Liked Music playlist aliases`() {
        assertEquals("LM", canonicalizeLikedPlaylistId("VLLM"))
        assertEquals("LM", canonicalizeLikedPlaylistId("VLLM1"))
        assertEquals("LM", canonicalizeLikedPlaylistId("LM"))
        assertEquals("PL123", canonicalizeLikedPlaylistId("PL123"))
    }

    private fun track(
        videoId: String,
        title: String,
        seconds: Int,
        artist: String,
    ) = Track(
        album = null,
        artists = listOf(Artist(id = null, name = artist)),
        duration = "",
        durationSeconds = seconds,
        isAvailable = true,
        isExplicit = false,
        likeStatus = null,
        thumbnails = null,
        title = title,
        videoId = videoId,
        videoType = null,
        category = null,
        feedbackTokens = null,
        resultType = null,
    )
}
