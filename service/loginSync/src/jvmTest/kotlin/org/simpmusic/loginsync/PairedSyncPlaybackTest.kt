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

    @Test
    fun playbackSnapshotWireCarriesRemoteCommandAndPosition() {
        val original =
            PlaybackSnapshotWire(
                deviceName = "Desktop",
                videoId = "xyz789",
                title = "Tai che con tim",
                positionMs = 45_000L,
                durationMs = 200_000L,
                isPlaying = true,
                command = "seek",
                commandPositionMs = 123_456L,
            )
        val encoded = PairedSyncWire.json.encodeToString(PlaybackSnapshotWire.serializer(), original)
        val decoded = PairedSyncWire.json.decodeFromString(PlaybackSnapshotWire.serializer(), encoded)
        assertEquals(original, decoded)
        assertEquals("seek", decoded.command)
        assertEquals(123_456L, decoded.commandPositionMs)
    }
}
