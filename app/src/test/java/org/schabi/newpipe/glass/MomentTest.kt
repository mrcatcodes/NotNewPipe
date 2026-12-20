// SPDX-License-Identifier: GPL-3.0-or-later
package org.schabi.newpipe.glass

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class MomentTest {
    private val first = Moment(0, "https://example.org/1", "Notes 🎵", "VIDEO_STREAM", 5400, 100, "सवाल")
    private val next = first.copy(position = 3400, created = 200)
    private val other = first.copy(service = 1, created = 300)

    @Test
    fun latestFirstAcrossStreams() {
        val all = listOf(first.encode(), other.encode(), next.encode())
        assertEquals(listOf(other, next, first), Moment.select(all, null, null))
    }

    @Test
    fun keepsOnlyMatchingServiceAndUrlInPlaybackOrder() {
        val records = listOf(first.encode(), other.encode(), next.encode(), first.copy(url = "other").encode())
        assertEquals(listOf(next, first), Moment.select(records, 0, first.url))
    }

    @Test
    fun editingANoteDoesNotDuplicateIt() {
        assertEquals(first.key, first.copy(note = "edited").key)
        assertNotEquals(first.key, other.key)
        assertNotEquals(first.key, next.key)
    }

    @Test
    fun toleratesDamagedRecordsWithoutLosingGoodOnes() {
        val records = listOf(null, 99, "{", first.encode(), next.copy(position = -1).encode())
        assertEquals(listOf(first), Moment.select(records, null, null))
    }
}
