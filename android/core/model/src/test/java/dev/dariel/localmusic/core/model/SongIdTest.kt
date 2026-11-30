package dev.dariel.localmusic.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SongIdTest {
    @Test
    fun value_roundTripsVolumeAndMediaStoreId() {
        val original = SongId("external_primary", 42)
        assertEquals(original, SongId.parse(original.value))
    }

    @Test
    fun parse_rejectsMalformedValues() {
        assertNull(SongId.parse("missing-id"))
        assertNull(SongId.parse("external:not-a-number"))
    }
}

