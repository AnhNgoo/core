/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file).
 */

package com.maxrave.domain.data.model.librarysync

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Minimal playback state shared between paired AG Player devices over encrypted LAN sync. */
data class PlaybackSnapshot(
    val deviceName: String = "",
    val videoId: String = "",
    val title: String = "",
    val artists: List<String> = emptyList(),
    val artworkUrl: String? = null,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isPlaying: Boolean = false,
    val updatedAtMs: Long = 0L,
) {
    val hasTrack: Boolean get() = videoId.isNotBlank() && title.isNotBlank()
}

/** Shared in-process bus connecting the active media handler with paired LAN sync. */
object PlaybackHandoffBus {
    private val _local = MutableStateFlow(PlaybackSnapshot())
    val local: StateFlow<PlaybackSnapshot> = _local.asStateFlow()

    private val _remote = MutableStateFlow<PlaybackSnapshot?>(null)
    val remote: StateFlow<PlaybackSnapshot?> = _remote.asStateFlow()

    fun updateLocal(snapshot: PlaybackSnapshot) {
        _local.value = snapshot
    }

    fun updateRemote(snapshot: PlaybackSnapshot?) {
        _remote.value = snapshot?.takeIf { it.hasTrack }
    }
}
