/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file). In short:
 * - Do not use this code in closed-source or non-GPL software. Any software
 *   that includes it and is distributed must be released, with its full
 *   source code, under the GPL v3.
 * - Keep this notice intact and show "Based on SimpMusic by maxrave-dev"
 *   in the app's About or Credits screen.
 * - Give modified versions a different name, application ID and icon, and do
 *   not use the SimpMusic name or logo.
 * - Do not use this code to train, fine-tune or evaluate AI models.
 *
 * Violations will be reported, including DMCA takedown notices to the
 * hosting service or app store.
 */

package com.maxrave.data.parser

import com.maxrave.domain.data.model.searchResult.playlists.PlaylistsResult
import com.maxrave.kotlinytmusicscraper.models.GridRenderer
import com.maxrave.kotlinytmusicscraper.models.MusicTwoRowItemRenderer

internal fun parseLibraryPlaylist(input: List<GridRenderer.Item>): List<PlaylistsResult> =
    input.mapNotNull { item ->
        item.musicTwoRowItemRenderer?.let(::parseMusicTwoRowPlaylistItem)
    }

internal fun parseNextLibraryPlaylist(input: List<MusicTwoRowItemRenderer>): List<PlaylistsResult> =
    input.mapNotNull(::parseMusicTwoRowPlaylistItem)

private fun parseMusicTwoRowPlaylistItem(renderer: MusicTwoRowItemRenderer): PlaylistsResult? {
    val browseId =
        renderer.navigationEndpoint
            ?.browseEndpoint
            ?.browseId
            ?.takeIf { it.isNotBlank() }
            ?: renderer.navigationEndpoint
                ?.watchPlaylistEndpoint
                ?.playlistId
                ?.takeIf { it.isNotBlank() }
            ?: renderer.navigationEndpoint
                ?.watchEndpoint
                ?.playlistId
                ?.takeIf { it.isNotBlank() }
            ?: renderer.playlistId
                ?.takeIf { it.isNotBlank() }
            ?: return null

    return PlaylistsResult(
        author =
            renderer.subtitle
                ?.runs
                ?.firstOrNull()
                ?.text ?: "",
        browseId = browseId,
        category = "",
        itemCount = "",
        resultType = "",
        thumbnails =
            renderer.thumbnailRenderer
                ?.musicThumbnailRenderer
                ?.thumbnail
                ?.thumbnails
                ?.toListThumbnail() ?: listOf(),
        title =
            renderer.title
                ?.runs
                ?.firstOrNull()
                ?.text ?: "",
    )
}
