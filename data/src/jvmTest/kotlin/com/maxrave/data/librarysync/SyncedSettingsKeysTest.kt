package com.maxrave.data.librarysync

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncedSettingsKeysTest {
    @Test
    fun includesCrossfadeAndAppearanceKeysWithoutSecrets() {
        val keys = SyncedSettings.KEYS
        assertTrue("crossfade_cover_ui" in keys)
        assertTrue("crossfade_enabled" in keys)
        assertTrue("output_bass_mono" in keys)
        assertTrue("title_marquee" in keys)
        assertTrue("car_accent_theme" in keys)
        assertTrue("import_mark_liked" in keys)

        val forbidden = listOf("cookie", "sp_dc", "proxy_password", "api_key", "ai_api_key", "lastfm_session_key", "desktop_own_volume")
        forbidden.forEach { secret ->
            assertFalse("Secret or device-only key $secret must never be synced", secret in keys)
        }
    }
}
