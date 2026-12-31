package com.maxrave.kotlinytmusicscraper

import com.maxrave.kotlinytmusicscraper.utils.mergeSetCookieHeaders
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class CookieRotationTest {
    @Test
    fun mergesRotatedSessionCookiesAndPreservesExistingOnes() {
        val current = "SAPISID=abc; __Secure-1PSIDTS=old-ts; SIDCC=old-cc; CUSTOM=keep"
        val updated =
            mergeSetCookieHeaders(
                current,
                listOf(
                    "__Secure-1PSIDTS=new-ts; Path=/; Secure; HttpOnly; SameSite=Lax",
                    "SIDCC=new-cc; Domain=.youtube.com; Path=/; Max-Age=31536000",
                    "__Secure-3PSIDTS=fresh-3ts; Path=/; Secure",
                    "VISITOR_INFO1_LIVE=ignore-me; Path=/",
                ),
            )
        assertNotNull(updated)
        assertEquals(
            "SAPISID=abc; __Secure-1PSIDTS=new-ts; SIDCC=new-cc; CUSTOM=keep; __Secure-3PSIDTS=fresh-3ts",
            updated,
        )
    }

    @Test
    fun ignoresUnchangedOrDeletionHeaders() {
        val current = "SAPISID=abc; __Secure-1PSIDTS=same-ts; SIDCC=same-cc"
        assertNull(
            mergeSetCookieHeaders(
                current,
                listOf(
                    "__Secure-1PSIDTS=same-ts; Path=/; Secure",
                    "SIDCC=; Path=/; Max-Age=0",
                    "SAPISID=wiped; Path=/; Max-Age=0",
                ),
            ),
        )
    }
}
