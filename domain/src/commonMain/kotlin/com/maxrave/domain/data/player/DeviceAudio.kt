/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Based on Muzix by jpcmpc123 (24c4247 / ca9e337).
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file).
 */

package com.maxrave.domain.data.player

import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.searchResult.songs.Artist
import com.maxrave.domain.data.model.searchResult.songs.Thumbnail

/** Prefix marking mediaIds backed directly by an on-device file or content URI. */
const val DEVICE_AUDIO_PREFIX = "device_audio:"

/** Returns true when [mediaId] refers to an on-device audio file rather than YouTube Music. */
fun isDeviceAudioId(mediaId: String?): Boolean = mediaId?.startsWith(DEVICE_AUDIO_PREFIX) == true

/** Encodes a local URI/path into a stable queue mediaId. */
fun deviceAudioMediaId(uri: String): String =
    if (uri.startsWith(DEVICE_AUDIO_PREFIX)) uri else "$DEVICE_AUDIO_PREFIX$uri"

/** Extracts the underlying `content://`, `file://`, or absolute file path from a device mediaId. */
fun deviceAudioUri(mediaId: String): String = mediaId.removePrefix(DEVICE_AUDIO_PREFIX)

/** One local audio file discovered on the user's device (Android MediaStore or Desktop ~/Music). */
data class DeviceAudioTrack(
    val uri: String,
    val title: String,
    val artist: String,
    val album: String = "",
    val durationSeconds: Int = 0,
    val artworkUri: String? = null,
) {
    fun toTrack(): Track =
        Track(
            album = null,
            artists = listOf(Artist(id = null, name = artist.ifBlank { "Unknown" })),
            duration = formatDuration(durationSeconds),
            durationSeconds = durationSeconds,
            isAvailable = true,
            isExplicit = false,
            likeStatus = null,
            thumbnails = artworkUri?.let { listOf(Thumbnail(height = 0, url = it, width = 0)) },
            title = title.ifBlank { uri.substringAfterLast('/') },
            videoId = deviceAudioMediaId(uri),
            videoType = null,
            category = "LOCAL",
            feedbackTokens = null,
            resultType = null,
        )

    private fun formatDuration(seconds: Int): String {
        if (seconds <= 0) return ""
        val min = seconds / 60
        val sec = seconds % 60
        return "$min:${sec.toString().padStart(2, '0')}"
    }
}
