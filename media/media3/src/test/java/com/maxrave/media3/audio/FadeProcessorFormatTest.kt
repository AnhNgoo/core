package com.maxrave.media3.audio

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor.AudioFormat
import androidx.media3.common.util.UnstableApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@UnstableApi
class FadeProcessorFormatTest {
    @Test
    fun processorsStayActiveForPcm16AndBypassOtherFormats() {
        val pcm16 = AudioFormat(48_000, 2, C.ENCODING_PCM_16BIT)
        val pcmFloat = AudioFormat(48_000, 2, C.ENCODING_PCM_FLOAT)
        for (processor in listOf(CrossfadeFilterAudioProcessor(), SleepFadeAudioProcessor { 1f })) {
            assertEquals(pcm16, processor.configure(pcm16))
            assertTrue(processor.isActive)
            assertEquals(AudioFormat.NOT_SET, processor.configure(pcmFloat))
            assertFalse(processor.isActive)
        }
    }
}
