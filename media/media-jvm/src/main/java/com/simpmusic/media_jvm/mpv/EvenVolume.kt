/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Based on Joseo by SrCapuchino (EvenVolume.kt, b3f1ee3).
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file).
 */

package com.simpmusic.media_jvm.mpv

import com.maxrave.common.MERGING_DATA_TYPE
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.repository.StreamRepository
import com.maxrave.logger.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * "Normalize volume" on Desktop (Windows/JVM): reads YouTube's reported `loudnessDb` per track
 * and lowers loud tracks via mpv's per-handle `volume-gain` without boosting peaks.
 */
internal class EvenVolume(
    private val scope: CoroutineScope,
    private val settings: DataStoreManager,
    private val streams: StreamRepository,
    private val liveHandles: ((MpvPlayer) -> Unit) -> Unit,
) {
    @Volatile
    private var enabled = false

    fun start() {
        scope.launch {
            settings.normalizeVolume.map { it == DataStoreManager.TRUE }.distinctUntilChanged().collect { on ->
                enabled = on
                liveHandles { handle -> handle.songId?.let { apply(handle, it) } }
            }
        }
    }

    fun apply(
        handle: MpvPlayer,
        songId: String,
    ) {
        handle.songId = songId
        scope.launch {
            val gain = if (enabled) gainOf(withContext(Dispatchers.IO) { loudnessOf(songId) }) else 0.0
            handle.setGain(gain)
            if (enabled) Logger.i("EvenVolume", "$songId: $gain dB")
        }
    }

    private suspend fun loudnessOf(songId: String): Float? =
        runCatching {
            streams.getNewFormat(songId).lastOrNull()?.loudnessDb
                ?: streams.getNewFormat("${MERGING_DATA_TYPE.VIDEO}$songId").lastOrNull()?.loudnessDb
        }.getOrNull()

    companion object {
        private const val TARGET_DB = -6.0
        private const val MOST_DB = -18.0
        private const val USUAL_DB = -1.0

        fun gainOf(loudnessDb: Float?): Double {
            val loudness = loudnessDb?.toDouble()?.takeIf { it.isFinite() && it in -40.0..20.0 } ?: USUAL_DB
            return (TARGET_DB - loudness).coerceIn(MOST_DB, 0.0)
        }
    }
}
