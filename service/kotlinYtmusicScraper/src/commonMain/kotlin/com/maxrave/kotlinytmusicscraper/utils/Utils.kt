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

package com.maxrave.kotlinytmusicscraper.utils

import com.maxrave.kotlinytmusicscraper.models.response.AudioData
import com.maxrave.logger.Logger
import kotlinx.serialization.json.Json
import kotlin.io.encoding.Base64

// "%02x".format / MessageDigest / java.time on Android and Desktop (Utils.android.kt / Utils.jvm.kt); iOS has its own.
expect fun ByteArray.toHex(): String

expect fun sha1(str: String): String

internal expect fun currentEpochSecond(): Long

fun parseCookieString(cookie: String): Map<String, String> =
    cookie
        .split(';')
        .map { it.trim() }
        .filter { it.isNotEmpty() && '=' in it }
        .associate {
            val parts = it.split('=', limit = 2)
            parts[0].trim() to parts[1].trim()
        }

private val YOUTUBE_AUTH_COOKIE_NAMES =
    setOf(
        "SID",
        "__Secure-1PSID",
        "__Secure-3PSID",
        "HSID",
        "SSID",
        "APISID",
        "SAPISID",
        "__Secure-1PAPISID",
        "__Secure-3PAPISID",
        "__Secure-1PSIDTS",
        "__Secure-3PSIDTS",
        "SIDCC",
        "__Secure-1PSIDCC",
        "__Secure-3PSIDCC",
        "LOGIN_INFO",
        "OSID",
        "__Secure-OSID",
        "PREF",
    )

/**
 * Merges rotated Google/YouTube `Set-Cookie` headers into an existing `Cookie` header string.
 * Returns the updated cookie string only if at least one tracked auth/session cookie changed;
 * ignores empty values and `Max-Age=0`/negative deletions so transient responses cannot wipe login state.
 */
fun mergeSetCookieHeaders(
    currentCookie: String,
    setCookies: List<String>,
): String? {
    if (currentCookie.isBlank() || setCookies.isEmpty()) return null
    val merged = LinkedHashMap<String, String>()
    currentCookie
        .split(';')
        .map { it.trim() }
        .filter { it.isNotEmpty() && '=' in it }
        .forEach { pair ->
            val (name, value) = pair.split('=', limit = 2)
            val key = name.trim()
            if (key.isNotEmpty()) merged[key] = value.trim()
        }
    var changed = false
    for (header in setCookies) {
        val parts = header.split(';').map { it.trim() }
        val first = parts.firstOrNull() ?: continue
        if ('=' !in first) continue
        val (rawName, rawValue) = first.split('=', limit = 2)
        val name = rawName.trim()
        val value = rawValue.trim()
        if (name !in YOUTUBE_AUTH_COOKIE_NAMES || value.isEmpty()) continue
        val maxAge =
            parts
                .drop(1)
                .firstOrNull { it.startsWith("Max-Age=", ignoreCase = true) }
                ?.substringAfter('=')
                ?.trim()
                ?.toLongOrNull()
        if (maxAge != null && maxAge <= 0L) continue
        if (merged[name] != value) {
            merged[name] = value
            changed = true
        }
    }
    return if (changed) merged.entries.joinToString("; ") { "${it.key}=${it.value}" } else null
}

fun String.parseTime(): Int? {
    try {
        val parts =
            if (this.contains(":")) split(":").map { it.toInt() } else split(".").map { it.toInt() }
        if (parts.size == 2) {
            return parts[0] * 60 + parts[1]
        }
        if (parts.size == 3) {
            return parts[0] * 3600 + parts[1] * 60 + parts[2]
        }
    } catch (e: Exception) {
        return null
    }
    return null
}

fun generateNetscapeCookies(
    cookies: Map<String, String>,
    domain: String = ".example.com",
    path: String = "/",
    secure: Boolean = false,
    httpOnly: Boolean = false,
    expirationTimeSeconds: Long = currentEpochSecond() + 86400 * 365,
): String {
    val header =
        "# Netscape HTTP Cookie File\n" +
            "# This is a generated file! Do not edit.\n\n"

    val cookieLines =
        cookies
            .map { (name, value) ->
                // Netscape format: domain, domainFlag, path, secure, expiration, name, value
                buildString {
                    append(domain)
                    append("\t")
                    append("TRUE") // domain flag - TRUE means domain includes subdomains
                    append("\t")
                    append(path)
                    append("\t")
                    append(if (secure) "TRUE" else "FALSE")
                    append("\t")
                    append(expirationTimeSeconds)
                    append("\t")
                    append(name)
                    append("\t")
                    append(value)
                }
            }.joinToString("\n")

    return header + cookieLines
}

fun String.decodeTidalManifest(): AudioData? {
    val decodedBytes = Base64.decode(this)
    val jsonString = decodedBytes.decodeToString()
    val json =
        Json {
            explicitNulls = false
            ignoreUnknownKeys = true
        }
    return try {
        json.decodeFromString<AudioData?>(jsonString)
    } catch (e: Exception) {
        Logger.e("Utils", "Failed to decode Tidal manifest: ${e.message}")
        e.printStackTrace()
        null
    }
}

fun String.decodeBase64(): String {
    val decodedBytes = Base64.decode(this)
    return decodedBytes.decodeToString()
}