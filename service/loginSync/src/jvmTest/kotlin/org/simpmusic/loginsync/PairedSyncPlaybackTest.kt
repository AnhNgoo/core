package org.simpmusic.loginsync

import kotlinx.serialization.encodeToString
import org.junit.Assert.assertEquals
import org.junit.Test

class PairedSyncPlaybackTest {
    @Test
    fun playbackSnapshotWireRoundTripsCleanly() {
        val original =
            PlaybackSnapshotWire(
                deviceName = "Pixel / Galaxy",
                videoId = "abc123",
                title = "Khong Mon Dang Ho Doi",
                artists = listOf("Nguyen Vi"),
                artworkUrl = "https://example.com/cover.jpg",
                positionMs = 94_000L,
                durationMs = 240_000L,
                isPlaying = true,
                updatedAtMs = 1_798_699_000_000L,
            )
        val encoded = PairedSyncWire.json.encodeToString(PlaybackSnapshotWire.serializer(), original)
        val decoded = PairedSyncWire.json.decodeFromString(PlaybackSnapshotWire.serializer(), encoded)
        assertEquals(original, decoded)
    }
}
