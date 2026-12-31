/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file).
 */

package com.maxrave.data.repository

import com.maxrave.data.search.SongFinder
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.searchResult.songs.Artist
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private fun runSuspend(block: suspend () -> Unit) {
    var failure: Throwable? = null
    block.startCoroutine(Continuation(EmptyCoroutineContext) { failure = it.exceptionOrNull() })
    failure?.let { throw it }
}

/** Verifies signed-out-first lookup and signed-in fallback for playlist imports (baotrq/core 9854388). */
class SongFinderTest {
    @Test
    fun `signedOutFirst uses signed-out hit without calling signed-in search`() =
        runSuspend {
            val authCalls = mutableListOf<Boolean>()
            val hit = track("orig", "Midnight City", 244, "M83")
            val finder =
                SongFinder(
                    searchSongsWithAuth = { _, setLogin ->
                        authCalls.add(setLogin)
                        Result.success(if (!setLogin) listOf(hit) else emptyList())
                    },
                    searchVideosWithAuth = { _, setLogin ->
                        authCalls.add(setLogin)
                        Result.success(emptyList())
                    },
                )

            val result = finder.find("Midnight City", listOf("M83"), 244, signedOutFirst = true)
            assertEquals(hit, result.getOrNull())
            assertEquals(listOf(false), authCalls)
        }

    @Test
    fun `signedOutFirst falls back to signed-in when signed-out misses`() =
        runSuspend {
            val authCalls = mutableListOf<Boolean>()
            val hit = track("signed-in", "Midnight City", 244, "M83")
            val finder =
                SongFinder(
                    searchSongsWithAuth = { _, setLogin ->
                        authCalls.add(setLogin)
                        Result.success(if (setLogin) listOf(hit) else emptyList())
                    },
                    searchVideosWithAuth = { _, setLogin ->
                        authCalls.add(setLogin)
                        Result.success(emptyList())
                    },
                )

            val result = finder.find("Midnight City", listOf("M83"), 244, signedOutFirst = true)
            assertEquals(hit, result.getOrNull())
            assertEquals(listOf(false, false, true), authCalls)
        }

    @Test
    fun `signedOutFirst falls back to signed-in when signed-out fails`() =
        runSuspend {
            val hit = track("signed-in", "Midnight City", 244, "M83")
            val finder =
                SongFinder(
                    searchSongsWithAuth = { _, setLogin ->
                        if (!setLogin) Result.failure(IllegalStateException("429")) else Result.success(listOf(hit))
                    },
                    searchVideosWithAuth = { _, _ -> Result.success(emptyList()) },
                )

            val result = finder.find("Midnight City", listOf("M83"), 244, signedOutFirst = true)
            assertEquals(hit, result.getOrNull())
        }

    @Test
    fun `default find stays signed-in`() =
        runSuspend {
            val authCalls = mutableListOf<Boolean>()
            val finder =
                SongFinder(
                    searchSongsWithAuth = { _, setLogin ->
                        authCalls.add(setLogin)
                        Result.success(emptyList())
                    },
                    searchVideosWithAuth = { _, setLogin ->
                        authCalls.add(setLogin)
                        Result.success(emptyList())
                    },
                )

            val result = finder.find("Unknown", listOf("Artist"), 200)
            assertNull(result.getOrNull())
            assertEquals(listOf(true, true), authCalls)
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
