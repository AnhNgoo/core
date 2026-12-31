/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file).
 */

package com.maxrave.domain.data.player

import com.maxrave.domain.mediaservice.handler.QueueRules
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private fun runSuspend(block: suspend () -> Unit) {
    var failure: Throwable? = null
    block.startCoroutine(Continuation(EmptyCoroutineContext) { failure = it.exceptionOrNull() })
    failure?.let { throw it }
}

class Qa78DomainFeaturesTest {
    @Test
    fun `device audio helpers round-trip uri and detect prefix`() {
        val uri = "content://media/external/audio/media/42"
        val id = deviceAudioMediaId(uri)
        assertTrue(isDeviceAudioId(id))
        assertFalse(isDeviceAudioId("dQw4w9WgXcQ"))
        assertEquals(uri, deviceAudioUri(id))
        assertEquals(id, DeviceAudioTrack(uri, "Demo", "Artist", durationSeconds = 125).toTrack().videoId)
        assertEquals("2:05", DeviceAudioTrack(uri, "Demo", "Artist", durationSeconds = 125).toTrack().duration)
    }

    @Test
    fun `finite queue policy covers device, local, downloaded, and podcast queues`() {
        assertTrue(QueueRules.isFiniteQueueSource("42", playlistType = com.maxrave.domain.mediaservice.handler.PlaylistType.LOCAL_PLAYLIST))
        assertTrue(QueueRules.isFiniteQueueSource("DEVICE_AUDIO"))
        assertTrue(QueueRules.isFiniteQueueSource("LOCAL_PLAYLIST"))
        assertTrue(QueueRules.isFiniteQueueSource("DOWNLOADED"))
        assertTrue(QueueRules.isFiniteQueueSource("PODCAST_1"))
        assertTrue(QueueRules.isFiniteQueueSource("ANY", firstMediaId = "device_audio:/music/a.mp3"))
        assertFalse(QueueRules.isFiniteQueueSource("RDAMVM123", firstMediaId = "dQw4w9WgXcQ"))
    }

    @Test
    fun `canvas still cache evicts least recently used entry`() =
        runSuspend {
            val cache = CanvasStillCache(maxEntries = 2)
            cache.put("a", "https://example.com/a.jpg")
            cache.put("b", "https://example.com/b.jpg")
            // Touch "a" so "b" becomes oldest.
            assertEquals("https://example.com/a.jpg", cache.get("a"))
            cache.put("c", "https://example.com/c.jpg")
            assertEquals(2, cache.size())
            assertNull(cache.get("b"))
            assertEquals("https://example.com/a.jpg", cache.get("a"))
            assertEquals("https://example.com/c.jpg", cache.get("c"))
        }

    @Test
    fun `bass mono collapses low-frequency stereo separation while preserving highs`() {
        val sampleRate = 48_000
        val kernel = StereoEffectKernel(EffectStage.OUTPUT)
        kernel.configure(sampleRate, channelCount = 2)
        kernel.sync(AudioEffects(delay = null, reverb = null, output = OutputMix(mono = false, balance = 0f, bassMono = true)))

        // Feed opposite-polarity 40 Hz sine (pure low bass side energy).
        var lowDiffSum = 0.0
        for (n in 0 until sampleRate / 2) {
            val s = sin(2.0 * PI * 40.0 * n / sampleRate)
            kernel.process(s, -s)
            if (n > sampleRate / 4) lowDiffSum += abs(kernel.left - kernel.right)
        }
        val avgLowDiff = lowDiffSum / (sampleRate / 4)

        // Feed opposite-polarity 5000 Hz sine (high stereo content).
        kernel.flush()
        var highDiffSum = 0.0
        for (n in 0 until sampleRate / 4) {
            val s = sin(2.0 * PI * 5_000.0 * n / sampleRate)
            kernel.process(s, -s)
            if (n > sampleRate / 8) highDiffSum += abs(kernel.left - kernel.right)
        }
        val avgHighDiff = highDiffSum / (sampleRate / 8)

        assertTrue(avgLowDiff < 0.45, "Expected low-bass stereo diff to be attenuated, got $avgLowDiff")
        assertTrue(avgHighDiff > 1.2, "Expected high-frequency stereo diff to remain wide, got $avgHighDiff")
    }
}
