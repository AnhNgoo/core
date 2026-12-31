package com.maxrave.media3.service.callback

import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceQueryCleanTest {
    @Test
    fun stripsVietnameseAndEnglishFillerPrefixes() {
        assertEquals("Lệ Lưu Ly", SimpleMediaSessionCallback.cleanVoiceQuery("phát bài Lệ Lưu Ly"))
        assertEquals("Có Sao Cũng Đành", SimpleMediaSessionCallback.cleanVoiceQuery("Mở bài hát Có Sao Cũng Đành"))
        assertEquals("nhạc chill", SimpleMediaSessionCallback.cleanVoiceQuery("bật nhạc chill"))
        assertEquals("Hotel California", SimpleMediaSessionCallback.cleanVoiceQuery("play Hotel California"))
        assertEquals("Lạc Trôi", SimpleMediaSessionCallback.cleanVoiceQuery("Lạc Trôi"))
        assertEquals("phát bài", SimpleMediaSessionCallback.cleanVoiceQuery("phát bài"))
    }
}
