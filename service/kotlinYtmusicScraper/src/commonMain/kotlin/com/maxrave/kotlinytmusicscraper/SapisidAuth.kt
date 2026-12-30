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

/**
 * Builds YouTube Music's SAPISID Authorization header using full Unix epoch seconds.
 * Supports modern sessions that carry only `__Secure-1PAPISID` or `__Secure-3PAPISID`
 * without a legacy `SAPISID` cookie.
 */
internal fun buildSapisidAuthorization(
    cookies: Map<String, String>,
    epochSeconds: Long,
    origin: String = "https://music.youtube.com",
): String? {
    val legacy = cookies["SAPISID"]?.takeIf { it.isNotBlank() }
    val firstParty = cookies["__Secure-1PAPISID"]?.takeIf { it.isNotBlank() }
    val thirdParty = cookies["__Secure-3PAPISID"]?.takeIf { it.isNotBlank() }
    val primary = legacy ?: thirdParty ?: firstParty ?: return null
    val parts = mutableListOf<String>()
    parts += "SAPISIDHASH ${epochSeconds}_${sha1("$epochSeconds $primary $origin")}"
    if (firstParty != null) {
        parts += "SAPISID1PHASH ${epochSeconds}_${sha1("$epochSeconds $firstParty $origin")}"
    }
    if (thirdParty != null) {
        parts += "SAPISID3PHASH ${epochSeconds}_${sha1("$epochSeconds $thirdParty $origin")}"
    }
    return parts.joinToString(" ")
}
