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

package com.maxrave.kotlinytmusicscraper

import com.maxrave.kotlinytmusicscraper.utils.sha1
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class SapisidAuthTest {
    @Test
    fun worksWhenOnlySecure3pApisidExists() {
        val epochSeconds = 1_763_865_600L
        val header = buildSapisidAuthorization(mapOf("__Secure-3PAPISID" to "test_3p_sapisid"), epochSeconds)
        val expected = sha1("$epochSeconds test_3p_sapisid https://music.youtube.com")
        assertEquals("SAPISIDHASH ${epochSeconds}_$expected SAPISID3PHASH ${epochSeconds}_$expected", header)
    }

    @Test
    fun includes1pAnd3pTokensWithFullEpochSeconds() {
        val epochSeconds = 1_763_865_600L
        val cookies =
            mapOf(
                "SAPISID" to "legacy_sapisid",
                "__Secure-1PAPISID" to "secure_1p",
                "__Secure-3PAPISID" to "secure_3p",
            )
        val header = assertNotNull(buildSapisidAuthorization(cookies, epochSeconds))
        val h0 = sha1("$epochSeconds legacy_sapisid https://music.youtube.com")
        val h1 = sha1("$epochSeconds secure_1p https://music.youtube.com")
        val h3 = sha1("$epochSeconds secure_3p https://music.youtube.com")
        assertEquals("SAPISIDHASH ${epochSeconds}_$h0 SAPISID1PHASH ${epochSeconds}_$h1 SAPISID3PHASH ${epochSeconds}_$h3", header)
    }

    @Test
    fun returnsNullWhenNoSapisidCookiesExist() {
        assertNull(buildSapisidAuthorization(mapOf("VISITOR_INFO1_LIVE" to "abc", "PREF" to "tz=UTC"), 1_763_865_600L))
    }

    @Test
    fun parseCookieStringHandlesMissingSpacesAndBase64Equals() {
        val parsed =
            com.maxrave.kotlinytmusicscraper.utils.parseCookieString(
                "CONSISTENCY=abc==;__Secure-3PAPISID=tok3p; SAPISID=tok0; bad_entry; ",
            )
        assertEquals("abc==", parsed["CONSISTENCY"])
        assertEquals("tok3p", parsed["__Secure-3PAPISID"])
        assertEquals("tok0", parsed["SAPISID"])
        assertEquals(3, parsed.size)
        assertNotNull(buildSapisidAuthorization(parsed, 1_763_865_600L))
    }
}
