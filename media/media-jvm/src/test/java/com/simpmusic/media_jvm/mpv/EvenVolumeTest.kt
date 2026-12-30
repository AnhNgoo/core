package com.simpmusic.media_jvm.mpv

import org.junit.Assert.assertEquals
import org.junit.Test

class EvenVolumeTest {
    @Test
    fun reducesLoudTracksAndNeverBoostsQuietOnes() {
        assertEquals(-6.0, EvenVolume.gainOf(0.0f), 0.001)
        assertEquals(-12.0, EvenVolume.gainOf(6.0f), 0.001)
        assertEquals(0.0, EvenVolume.gainOf(-10.0f), 0.001)
        assertEquals(-18.0, EvenVolume.gainOf(20.0f), 0.001)
        assertEquals(-5.0, EvenVolume.gainOf(null), 0.001)
        assertEquals(-5.0, EvenVolume.gainOf(Float.NaN), 0.001)
    }
}
