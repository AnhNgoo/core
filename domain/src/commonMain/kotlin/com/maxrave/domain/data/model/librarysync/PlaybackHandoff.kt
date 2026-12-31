/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file).
 */

package com.maxrave.domain.data.model.librarysync

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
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

/** Remote playback control command forwarded over paired LAN sync ("play_pause", "next", "prev", "seek"). */
data class RemotePlaybackCommand(
    val action: String,
    val positionMs: Long? = null,
)

/** Shared in-process bus connecting the active media handler with paired LAN sync. */
object PlaybackHandoffBus {
    private val _local = MutableStateFlow(PlaybackSnapshot())
    val local: StateFlow<PlaybackSnapshot> = _local.asStateFlow()

    private val _remote = MutableStateFlow<PlaybackSnapshot?>(null)
    val remote: StateFlow<PlaybackSnapshot?> = _remote.asStateFlow()

    private val _outboundCommand = MutableStateFlow<RemotePlaybackCommand?>(null)
    val outboundCommand: StateFlow<RemotePlaybackCommand?> = _outboundCommand.asStateFlow()

    private val _incomingCommands = MutableSharedFlow<RemotePlaybackCommand>(extraBufferCapacity = 8)
    val incomingCommands: SharedFlow<RemotePlaybackCommand> = _incomingCommands.asSharedFlow()

    fun updateLocal(snapshot: PlaybackSnapshot) {
        _local.value = snapshot
    }

    fun updateLocalPosition(positionMs: Long, durationMs: Long) {
        val current = _local.value
        if (!current.hasTrack) return
        _local.value =
            current.copy(
                positionMs = positionMs.coerceAtLeast(0L),
                durationMs = if (durationMs > 0L) durationMs else current.durationMs,
            )
    }

    fun updateRemote(snapshot: PlaybackSnapshot?) {
        _remote.value = snapshot?.takeIf { it.hasTrack }
    }

    fun queueCommand(action: String, positionMs: Long? = null) {
        val trimmed = action.trim()
        if (trimmed.isEmpty()) return
        _outboundCommand.value = RemotePlaybackCommand(trimmed, positionMs)
    }

    fun takeOutboundCommand(): RemotePlaybackCommand? {
        val pending = _outboundCommand.value ?: return null
        _outboundCommand.value = null
        return pending
    }

    fun dispatchIncoming(command: RemotePlaybackCommand) {
        if (command.action.isBlank()) return
        _incomingCommands.tryEmit(command)
    }
}
