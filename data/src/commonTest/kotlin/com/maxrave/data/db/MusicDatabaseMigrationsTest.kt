package com.maxrave.data.db

import kotlin.test.Test
import kotlin.test.assertEquals

class MusicDatabaseMigrationsTest {
    @Test
    fun manualMigrationsCoverAllLegacyGaps() {
        val edges = musicDatabaseManualMigrations().map { it.startVersion to it.endVersion }
        assertEquals(listOf(5 to 6, 10 to 11, 12 to 13), edges)
    }
}
