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

package com.maxrave.media3.carapp

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.CarIcon
import androidx.car.app.model.Header
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import androidx.core.net.toUri
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.mediaservice.handler.playFromQueue
import com.maxrave.media3.R
import com.maxrave.media3.utils.CoilBitmapLoader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Queue screen backed directly by [MediaPlayerHandler.queueData] instead of
 * the player timeline — the dual-player crossfade adapter only ever exposes a
 * single item to the session, so the host's built-in queue cannot show the
 * real queue.
 */
@UnstableApi
internal class QueueCarScreen(
    carContext: CarContext,
) : Screen(carContext),
    KoinComponent {
    private val handler: MediaPlayerHandler by inject()
    private val screenScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val bitmapLoader = CoilBitmapLoader(carContext, screenScope)
    private var artwork = mutableMapOf<String, CarIcon>()
    private val loadingArtwork = mutableSetOf<String>()
    private var page = 0
    private var lastTrackIds: List<String> = emptyList()

    init {
        lifecycle.addObserver(
            object : DefaultLifecycleObserver {
                override fun onDestroy(owner: LifecycleOwner) {
                    screenScope.cancel()
                }
            },
        )
        screenScope.launch {
            handler.queueData.collect {
                val trackIds = it?.data?.listTracks.orEmpty().map { track -> track.videoId }
                if (CarQueue.shouldResetPage(lastTrackIds, trackIds)) {
                    page = 0
                }
                lastTrackIds = trackIds
                // Images are keyed by video ID; bound the cache to the live queue.
                artwork.keys.retainAll(trackIds.toSet())
                invalidate()
            }
        }
        screenScope.launch {
            handler.nowPlaying.collect { invalidate() }
        }
    }

    override fun onGetTemplate(): Template {
        val queue = handler.queueData.value?.data
        val tracks = queue?.listTracks.orEmpty()
        val maxRows = carContext.listContentLimit()

        // Show recently played tracks right above the current row plus all upcoming tracks.
        val currentIndex = queue?.playingIndex ?: -1
        val window = CarQueue.windowWithHistory(tracks.size, currentIndex, maxRows, page)
        val visibleTracks = window.map { tracks[it] }
        val artworkItems = visibleTracks.map { track ->
            MediaItem.Builder().setMediaId(track.videoId).setMediaMetadata(
                MediaMetadata.Builder().setArtworkUri(track.thumbnails?.lastOrNull()?.url?.toUri()).build(),
            ).build()
        }
        loadArtworkInto(screenScope, bitmapLoader, artworkItems, maxRows.coerceAtLeast(1), artwork, "QueueCarScreen", loadingArtwork, ::invalidate)

        val itemListBuilder =
            ItemList
                .Builder()
                .setNoItemsMessage(carContext.getString(R.string.car_queue_empty))
        visibleTracks.forEachIndexed { offset, track ->
            val index = window.first + offset
            val isPlaying = index == currentIndex
            val isPlayed = currentIndex >= 0 && index < currentIndex
            itemListBuilder.addItem(
                Row
                    .Builder()
                    .setTitle(track.title)
                    .apply {
                        artwork[track.videoId]?.let { setImage(it) }
                        val artists = track.artists?.joinToString(", ") { it.name }.orEmpty()
                        when {
                            isPlaying ->
                                addText(
                                    if (artists.isNotBlank()) {
                                        carContext.nowPlayingText(artists)
                                    } else {
                                        carContext.getString(R.string.car_now_playing_plain)
                                    },
                                )
                            isPlayed ->
                                addText(
                                    if (artists.isNotBlank()) {
                                        carContext.getString(R.string.car_previously_played, artists)
                                    } else {
                                        carContext.getString(R.string.car_previously_played_plain)
                                    },
                                )
                            artists.isNotBlank() -> addText(artists)
                        }
                    }.setOnClickListener {
                        handler.playFromQueue(track, index)
                    }.build(),
            )
        }

        return ListTemplate
            .Builder()
            // Standard identity so the host draws the equalizer panel;
            // navigating on tap is the app's job via the listener
            .addAction(
                Action
                    .Builder(Action.MEDIA_PLAYBACK)
                    .setOnClickListener {
                        // The queue is always pushed from the playback screen
                        screenManager.pop()
                    }.build(),
            )
            .setHeader(
                Header
                    .Builder()
                    .setStartHeaderAction(Action.BACK)
                    .setTitle(queue?.playlistName?.takeIf { it.isNotBlank() } ?: carContext.getString(R.string.car_queue))
                    .apply {
                        if (!window.isEmpty() && window.first > 0) {
                            addEndHeaderAction(Action.Builder().setTitle(carContext.getString(R.string.car_queue_previous)).setOnClickListener { page--; invalidate() }.build())
                        }
                        if (!window.isEmpty() && window.last < tracks.lastIndex) {
                            addEndHeaderAction(Action.Builder().setTitle(carContext.getString(R.string.car_queue_next)).setOnClickListener { page++; invalidate() }.build())
                        }
                    }
                    .build(),
            ).setSingleList(itemListBuilder.build())
            .build()
    }
}
