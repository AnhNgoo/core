/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Based on Nhac Nheo by baotrq (baotrq/core 9ad0431).
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file).
 */

package org.simpmusic.lyrics.parser

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class YouLyPlusParserTest {
    @Test
    fun `parses word-synced YouLyPlus response`() {
        val raw =
            """
            {
              "type": "Word",
              "lyrics": [
                {
                  "time": 1200,
                  "duration": 1800,
                  "text": "Hello world",
                  "syllabus": [
                    {"time": 1200, "duration": 700, "text": "Hello"},
                    {"time": 1900, "duration": 1100, "text": "world"}
                  ]
                },
                { "time": 3500, "duration": 1000, "text": "   " }
              ]
            }
            """.trimIndent()
        val parsed = parseYouLyPlusLyrics(raw, id = "ylp1")
        assertNotNull(parsed)
        assertEquals("ylp1", parsed.id)
        assertEquals("RICH_SYNCED", parsed.lyrics?.syncType)
        assertEquals(1, parsed.lyrics?.lines?.size)
        val line = parsed.lyrics?.lines?.first()
        assertEquals("1200", line?.startTimeMs)
        assertEquals("3000", line?.endTimeMs)
        assertEquals(listOf("Hello", "world"), line?.syllables)
    }

    @Test
    fun `parses line-synced response and rejects empty or invalid json`() {
        val lineRaw = """{"type":"Line","lyrics":[{"time":500,"duration":0,"text":"Line one"}]}"""
        val parsed = parseYouLyPlusLyrics(lineRaw)
        assertNotNull(parsed)
        assertEquals("LINE_SYNCED", parsed.lyrics?.syncType)
        assertNull(parseYouLyPlusLyrics("""{"lyrics":[]}"""))
        assertNull(parseYouLyPlusLyrics("not json"))
    }
}
